/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

package tech.qiantong.qdata.module.att.service.resource.impl;

import tech.qiantong.qdata.common.utils.MessageUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ContentDisposition;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.api.ds.api.service.resource.IDsResourceService;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceAvailableRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceClassRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceDetailRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceSaveReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceVersionRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceVersionSaveReqVO;
import tech.qiantong.qdata.module.att.convert.resource.AttResourceFunctionConvert;
import tech.qiantong.qdata.module.att.convert.resource.AttResourceRefConvert;
import tech.qiantong.qdata.module.att.convert.resource.AttResourceVersionConvert;
import tech.qiantong.qdata.module.att.dal.dataobject.project.AttProjectDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceFunctionDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceRefDO;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceVersionDO;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceFunctionMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceRefMapper;
import tech.qiantong.qdata.module.att.dal.mapper.resource.AttResourceVersionMapper;
import tech.qiantong.qdata.module.att.service.project.IAttProjectService;
import tech.qiantong.qdata.module.att.service.resource.IAttResourceFileService;
import tech.qiantong.qdata.module.att.service.resource.IAttResourceService;
import tech.qiantong.qdata.module.att.service.resource.IAttResourceVersionService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Slf4j
@Service
@EnableScheduling
public class AttResourceFileServiceImpl implements IAttResourceFileService {

    @Resource
    private IAttResourceService resourceService;
    @Resource
    private IAttResourceVersionService versionService;
    @Resource
    private AttResourceMapper resourceMapper;
    @Resource
    private AttResourceVersionMapper versionMapper;
    @Resource
    private AttResourceFunctionMapper functionMapper;
    @Resource
    private AttResourceRefMapper refMapper;
    @Resource
    private IAttProjectService projectService;
    @Resource
    private AttResourceAccess access;
    @Resource
    private IDsResourceService storage;
    @Resource
    private TransactionTemplate transaction;
    @Resource
    private AttResourceCatalog catalog;

    @Override
    public Long create(AttResourceSaveReqVO request, MultipartFile file, String changeNote) {
        if (request.getId() != null || (!"FILE".equals(request.getResourceType())
                && !"JAR".equals(request.getResourceType()))) {
            throw new ServiceException("att.resource.pickValidType", "Select a valid resource type.");
        }
        if ("PUBLIC".equals(request.getScope())) {
            access.requirePlatformAdmin();
        } else {
            access.requireProject(request.getProjectId());
        }
        request.setChangeNote(changeNote == null ? MessageUtils.messageWithFallback("att.resource.initialNote", "Initial version") : changeNote);
        return upload(request, null, file).getResourceId();
    }

    @Override
    public AttResourceVersionRespVO uploadVersion(Long resourceId, MultipartFile file, String changeNote) {
        AttResourceDO resource = resourceMapper.selectById(resourceId);
        access.requireWrite(resource);
        AttResourceSaveReqVO request = BeanUtils.toBean(resource, AttResourceSaveReqVO.class);
        request.setBaseVersionId(resource.getCurrentVersionId());
        request.setChangeNote(changeNote);
        request.setFileType(AttResourceFormats.detectFileType(file.getOriginalFilename()));
        return upload(request, resourceId, file);
    }

    @Override
    public int save(AttResourceSaveReqVO request, MultipartFile file) {
        if (request.getId() == null) {
            throw new ServiceException("att.resource.missingResource", "Resource not found.");
        }
        AttResourceDO resource = resourceMapper.selectById(request.getId());
        access.requireWrite(resource);
        if (file != null) {
            upload(request, resource.getId(), file);
            return 1;
        }
        return Objects.requireNonNull(transaction.execute(status -> {
            AttResourceDO locked = lockResource(resource.getId());
            if (versionMapper.selectCount(Wrappers.<AttResourceVersionDO>lambdaQuery()
                    .eq(AttResourceVersionDO::getResourceId, locked.getId())
                    .eq(AttResourceVersionDO::getStatus, "UPLOADING")) > 0) {
                throw new ServiceException("att.resource.uploadRunning", "The resource is uploading. Try again shortly.");
            }
            return updateMetadata(request, locked);
        }));
    }

    private int updateMetadata(AttResourceSaveReqVO request, AttResourceDO resource) {
        int changed = resourceService.updateAttResource(request);
        if (resource.getCurrentVersionId() != null) {
            AttResourceVersionDO version = requireVersion(resource.getCurrentVersionId());
            String type = AttResourceFormats.fileType(resource.getResourceType(), version.getFileName(), request.getFileType());
            if (!Objects.equals(type, version.getFileType())) {
                versionMapper.update(null, Wrappers.<AttResourceVersionDO>lambdaUpdate()
                        .eq(AttResourceVersionDO::getId, version.getId())
                        .set(AttResourceVersionDO::getFileType, type));
            }
        }
        return changed;
    }

    private AttResourceVersionRespVO upload(AttResourceSaveReqVO request, Long resourceId, MultipartFile file) {
        Path temporaryFile = temporaryFile();
        try {
            if (file == null) {
                throw new ServiceException("att.resource.pickFile", "Select a resource file.");
            }
            if (file.getSize() > AttResourceJar.MAX_BYTES) {
                throw new ServiceException("att.resource.fileLimit", "A resource file cannot exceed 500 MB.");
            }
            String name = file.getOriginalFilename();
            AttResourceFormats.requireMatch(request.getResourceType(), name);
            AttResourceJar.Metadata metadata;
            try (InputStream input = file.getInputStream()) {
                metadata = AttResourceJar.inspectUpload(name, input, temporaryFile, "JAR".equals(request.getResourceType()));
            }
            String fileType = AttResourceFormats.fileType(request.getResourceType(), name, request.getFileType());
            AttResourceVersionDO version = Objects.requireNonNull(transaction.execute(status -> {
                Long id = resourceId == null ? resourceService.createAttResource(request) : resourceId;
                AttResourceDO resource = lockResource(id);
                access.requireWrite(resource);
                AttResourceVersionDO current = resource.getCurrentVersionId() == null ? null
                        : requireVersion(resource.getCurrentVersionId());
                if (resourceId != null && !Objects.equals(request.getBaseVersionId(), resource.getCurrentVersionId())) {
                    throw new ServiceException("att.resource.versionChanged", "The resource version has changed. Refresh and edit it again.");
                }
                if (versionMapper.selectCount(Wrappers.<AttResourceVersionDO>lambdaQuery()
                        .eq(AttResourceVersionDO::getResourceId, id).eq(AttResourceVersionDO::getStatus, "UPLOADING")) > 0) {
                    throw new ServiceException("att.resource.uploadRunning", "The resource is uploading. Try again shortly.");
                }
                if (current != null && Objects.equals(current.getSha256(), metadata.getSha256())) {
                    updateMetadata(request, resource);
                    return requireVersion(current.getId());
                }
                return reserve(resource, metadata, request, fileType);
            }));
            if ("READY".equals(version.getStatus())) {
                return AttResourceVersionConvert.INSTANCE.convertToRespVO(version);
            }
            Long versionId = version.getId();
            try {
                storage.upload(version.getStoragePath(), temporaryFile);
                Long storedSize = storage.getFileSize(version.getStoragePath());
                if (!Objects.equals(version.getFileSize(), storedSize)) {
                    throw new ServiceException("att.resource.uploadSizeMismatch", "The scheduler file size differs from the uploaded file size.");
                }
                return transaction.execute(status -> {
                    AttResourceDO resource = lockResource(version.getResourceId());
                    AttResourceVersionDO uploading = requireVersion(versionId);
                    if (!"UPLOADING".equals(uploading.getStatus())) {
                        throw new ServiceException("att.resource.uploadTimeout", "The resource upload timed out.");
                    }
                    if (resourceId != null) {
                        resourceService.updateAttResource(request);
                    }
                    AttResourceVersionSaveReqVO update = BeanUtils.toBean(uploading, AttResourceVersionSaveReqVO.class);
                    update.setStatus("READY");
                    versionService.updateAttResourceVersion(update);
                    return AttResourceVersionConvert.INSTANCE.convertToRespVO(requireVersion(versionId));
                });
            } catch (RuntimeException failure) {
                try {
                    failUploadAndClean(versionId, false);
                    if (resourceId == null) {
                        transaction.executeWithoutResult(status -> {
                            lockResource(version.getResourceId());
                            versionService.removeAttResourceVersion(Collections.singleton(versionId));
                            resourceService.removeAttResource(Collections.singleton(version.getResourceId()));
                        });
                    }
                } catch (RuntimeException cleanupFailure) {
                    log.warn("资源版本 {} 上传失败后的清理待重试", versionId, cleanupFailure);
                }
                throw failure;
            }
        } catch (IOException e) {
            throw new ServiceException("att.resource.readFailed", "Could not read the resource file.");
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    private AttResourceVersionDO reserve(AttResourceDO resource, AttResourceJar.Metadata file,
                                         AttResourceSaveReqVO change, String fileType) {
        Long resourceId = resource.getId();
        int versionNo = Math.addExact(versionMapper.selectMaxVersionNo(resourceId), 1);
        String path = IDsResourceService.ROOT + IDsResourceService.MANAGED_DIRECTORY + resourceId + "/v" + versionNo + "/"
                + AttResourceFormats.storageName(file.getName());
        if (path.length() > 128) {
            throw new ServiceException("att.resource.pathLimit", "The storage path exceeds 128 characters. Shorten the file name.");
        }
        AttResourceVersionSaveReqVO request = new AttResourceVersionSaveReqVO();
        request.setResourceId(resourceId);
        request.setVersionNo(versionNo);
        request.setFileName(file.getName());
        request.setFileType(fileType);
        request.setStoragePath(path);
        request.setFileSize(file.getSize());
        request.setSha256(file.getSha256());
        request.setMainClass(file.getMainClass());
        request.setStatus("UPLOADING");
        request.setChangeNote(change.getChangeNote() == null || change.getChangeNote().trim().isEmpty()
                ? MessageUtils.messageWithFallback("att.resource.replacedNote", "Resource file replaced") : change.getChangeNote().trim());
        request.setValidFlag(true);
        request.setFileSource("LOCAL");
        return requireVersion(versionService.createAttResourceVersion(request));
    }

    @Override
    public AttResourceDetailRespVO detail(Long resourceId) {
        AttResourceDO resource = resourceService.getAttResourceById(resourceId);
        AttResourceDetailRespVO response = BeanUtils.toBean(resource, AttResourceDetailRespVO.class);
        response.setVersions(AttResourceVersionConvert.INSTANCE.convertToRespVOList(versionMapper.selectList(
                Wrappers.<AttResourceVersionDO>lambdaQuery().eq(AttResourceVersionDO::getResourceId, resourceId)
                        .orderByDesc(AttResourceVersionDO::getVersionNo))));
        response.setFunctions(AttResourceFunctionConvert.INSTANCE.convertToRespVOList(
                functionMapper.selectList(AttResourceFunctionDO::getResourceId, resourceId)));
        Long userId = SecurityUtils.getUserId();
        Set<Long> visibleProjects = projectService.getCurrentUserList(userId).stream()
                .filter(project -> Boolean.TRUE.equals(project.getValidFlag()))
                .map(AttProjectDO::getId).collect(Collectors.toSet());
        List<AttResourceRefDO> references = visibleProjects.isEmpty() ? Collections.emptyList() : refMapper.selectList(
                Wrappers.<AttResourceRefDO>lambdaQuery().eq(AttResourceRefDO::getResourceId, resourceId)
                        .in(AttResourceRefDO::getProjectId, visibleProjects).orderByDesc(AttResourceRefDO::getId));
        response.setReferences(AttResourceRefConvert.INSTANCE.convertToRespVOList(references));
        catalog.enrich(Collections.singletonList(response));
        return response;
    }

    @Override
    public AttResourceAvailableRespVO available(Long projectId, String engineType, String usageType) {
        access.requireProject(projectId);
        if (engineType != null && !"SPARK".equals(engineType) && !"FLINK".equals(engineType)) {
            throw new ServiceException("att.resource.unsupportedEngine", "Unsupported resource engine.");
        }
        if (usageType != null && !"TASK_JAR".equals(usageType) && !"UDF_JAR".equals(usageType)) {
            throw new ServiceException("att.resource.unsupportedUsage", "Unsupported resource usage.");
        }
        List<AttResourceDO> resources = resourceMapper.selectList(Wrappers.<AttResourceDO>lambdaQuery()
                .eq(AttResourceDO::getValidFlag, true)
                .eq(engineType != null, AttResourceDO::getEngineType, engineType)
                .eq(usageType != null, AttResourceDO::getUsageType, usageType)
                .and(scope -> scope.eq(AttResourceDO::getScope, "PUBLIC").or()
                        .eq(AttResourceDO::getScope, "PROJECT").eq(AttResourceDO::getProjectId, projectId))
                .orderByDesc(AttResourceDO::getScope).orderByAsc(AttResourceDO::getName));
        List<AttResourceDetailRespVO> result = new ArrayList<>();
        List<AttResourceFunctionDO> availableFunctions = new ArrayList<>();
        for (AttResourceDO item : resources) {
            List<AttResourceVersionDO> ready = versionMapper.selectList(Wrappers.<AttResourceVersionDO>lambdaQuery()
                    .eq(AttResourceVersionDO::getResourceId, item.getId())
                    .eq(AttResourceVersionDO::getStatus, "READY").eq(AttResourceVersionDO::getValidFlag, true)
                    .orderByDesc(AttResourceVersionDO::getVersionNo));
            if (ready.isEmpty()) {
                continue;
            }
            AttResourceDetailRespVO value = BeanUtils.toBean(item, AttResourceDetailRespVO.class);
            value.setVersions(AttResourceVersionConvert.INSTANCE.convertToRespVOList(ready));
            result.add(value);
            if ("UDF_JAR".equals(item.getUsageType())) {
                Set<Long> versionIds = ready.stream().map(AttResourceVersionDO::getId).collect(Collectors.toSet());
                functionMapper.selectList(AttResourceFunctionDO::getResourceId, item.getId()).stream()
                        .filter(function -> Boolean.TRUE.equals(function.getValidFlag())
                                && versionIds.contains(function.getVersionId()))
                        .forEach(availableFunctions::add);
            }
        }
        return new AttResourceAvailableRespVO(result,
                AttResourceFunctionConvert.INSTANCE.convertToRespVOList(availableFunctions));
    }

    @Override
    public void download(Long versionId, HttpServletResponse response) {
        AttResourceVersionDO version = readyVersion(versionId);
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", ContentDisposition.attachment()
                .filename(version.getFileName(), StandardCharsets.UTF_8).build().toString());
        response.setContentLengthLong(version.getFileSize());
        try {
            storage.download(version.getStoragePath(), response.getOutputStream());
        } catch (IOException e) {
            throw new ServiceException("att.resource.downloadFailed", "Could not write the download file.");
        } catch (ServiceException e) {
            if (!response.isCommitted()) {
                response.reset();
            }
            throw e;
        }
    }

    @Override
    public List<AttResourceClassRespVO> listClasses(Long versionId) {
        AttResourceVersionDO version = readyVersion(versionId);
        AttResourceDO resource = resourceMapper.selectById(version.getResourceId());
        if (!"JAR".equals(resource.getResourceType())) {
            throw new ServiceException("att.resource.jarClassOnly", "Implementation classes are available for JAR resources only.");
        }
        String engine = resource.getEngineType();
        Map<String, String> classes = readClasses(version);
        return classes.entrySet().stream().map(entry -> new AttResourceClassRespVO(entry.getKey(),
                entry.getValue(), AttResourceJar.functionTypes(engine, entry.getKey(), classes)))
                .collect(Collectors.toList());
    }

    @Override
    public void validateFunctionClass(Long versionId, String engine, String name, String type) {
        if (name == null || !AttResourceJar.CLASS_NAME.matcher(name).matches()) {
            throw new ServiceException("att.resource.invalidClass", "Enter a valid fully qualified Java class name.");
        }
        AttResourceVersionDO version = readyVersion(versionId);
        Map<String, String> classes = readClasses(version);
        if (!classes.containsKey(name)) {
            throw new ServiceException("att.resource.missingClass", "Implementation class not found in the selected JAR: {0}", name);
        }
        if (!AttResourceJar.functionTypes(engine, name, classes).contains(type)) {
            throw new ServiceException("att.resource.classMismatch", "The implementation class does not match the selected engine or function type: {0}", name);
        }
    }

    private Map<String, String> readClasses(AttResourceVersionDO version) {
        Path file = temporaryFile();
        try {
            try (OutputStream output = new FilterOutputStream(Files.newOutputStream(file)) {
                private long bytes;

                @Override
                public void write(int value) throws IOException {
                    verifySize(1);
                    out.write(value);
                }

                @Override
                public void write(byte[] buffer, int offset, int length) throws IOException {
                    verifySize(length);
                    out.write(buffer, offset, length);
                }

                private void verifySize(int count) throws IOException {
                    bytes += count;
                    if (bytes > version.getFileSize() || bytes > AttResourceJar.MAX_BYTES) {
                        throw new IOException("下载文件超过记录大小");
                    }
                }
            }) {
                storage.download(version.getStoragePath(), output);
            }
            if (Files.size(file) != version.getFileSize()) {
                throw new ServiceException("att.resource.versionSizeMismatch", "The file size differs from the version record.");
            }
            return AttResourceJar.classes(file);
        } catch (IOException e) {
            throw new ServiceException("att.resource.readClassFailed", "Could not read a class file in the JAR.");
        } finally {
            deleteTemporaryFile(file);
        }
    }

    @Override
    public int deleteVersion(Long versionId) {
        AttResourceVersionDO snapshot = requireVersion(versionId);
        return Objects.requireNonNull(transaction.execute(status -> {
            access.requireWrite(lockResource(snapshot.getResourceId()));
            AttResourceVersionDO version = requireVersion(versionId);
            requireDeletable(version);
            versionMapper.update(null, Wrappers.<AttResourceVersionDO>lambdaUpdate()
                    .eq(AttResourceVersionDO::getId, versionId)
                    .set(AttResourceVersionDO::getStatus, "FAILED")
                    .set(AttResourceVersionDO::getValidFlag, true));
            functionMapper.delete(Wrappers.<AttResourceFunctionDO>lambdaQuery()
                    .eq(AttResourceFunctionDO::getVersionId, versionId));
            return versionService.removeAttResourceVersion(Collections.singleton(versionId));
        }));
    }

    @Override
    public List<Long> checkDelete(Collection<Long> ids) {
        return resourceMapper.selectBatchIds(new TreeSet<>(ids)).stream()
                .filter(this::canDeleteResource)
                .filter(resource -> refMapper.selectCount(AttResourceRefDO::getResourceId, resource.getId()) == 0)
                .map(AttResourceDO::getId)
                .collect(Collectors.toList());
    }

    private boolean canDeleteResource(AttResourceDO resource) {
        return access.canWrite(resource)
                && !Boolean.TRUE.equals(resource.getValidFlag())
                && versionMapper.selectCount(Wrappers.<AttResourceVersionDO>lambdaQuery()
                        .eq(AttResourceVersionDO::getResourceId, resource.getId())
                        .eq(AttResourceVersionDO::getStatus, "UPLOADING")) == 0;
    }

    @Override
    public int deleteResources(Collection<Long> ids) {
        int deleted = 0;
        for (Long id : new TreeSet<>(ids)) {
            Integer count = transaction.execute(status -> {
                AttResourceDO resource = resourceMapper.selectByIdForUpdate(id);
                if (!canDeleteResource(resource) || refMapper.hasReferencesForUpdate(id)) {
                    return 0;
                }
                List<AttResourceVersionDO> rows = versionMapper.selectList(AttResourceVersionDO::getResourceId, id);
                rows.forEach(this::requireDeletable);
                for (AttResourceVersionDO version : rows) {
                    deleteVersion(version.getId());
                }
                return resourceService.removeAttResource(Collections.singleton(id));
            });
            deleted += Objects.requireNonNull(count);
        }
        return deleted;
    }

    private void requireDeletable(AttResourceVersionDO version) {
        if ("UPLOADING".equals(version.getStatus())) {
            throw new ServiceException("att.resource.uploadingDelete", "Uploading versions cannot be deleted.");
        }
        List<AttResourceRefDO> refs = refMapper.selectList(AttResourceRefDO::getVersionId, version.getId());
        if (!refs.isEmpty()) {
            throw new ServiceException("att.resource.versionTaskRefs", "Tasks reference this version. Task IDs: {0}", refs.stream()
                    .map(AttResourceRefDO::getTaskId).distinct().map(String::valueOf).collect(Collectors.joining("、")));
        }
    }

    @Scheduled(fixedDelayString = "${att.resource.cleanup-delay-ms:60000}")
    public void cleanStaleUploads() {
        Date deadline = Date.from(Instant.now().minus(30, ChronoUnit.MINUTES));
        PageParam page = new PageParam();
        page.setPageNum(1);
        page.setPageSize(100);
        List<AttResourceVersionDO> versions = versionMapper.selectPage(page,
                Wrappers.<AttResourceVersionDO>lambdaQuery()
                        .and(query -> query.eq(AttResourceVersionDO::getStatus, "UPLOADING")
                                .lt(AttResourceVersionDO::getCreateTime, deadline)
                                .or().eq(AttResourceVersionDO::getStatus, "FAILED")
                                .eq(AttResourceVersionDO::getValidFlag, true))
                        .orderByAsc(AttResourceVersionDO::getUpdateTime)).getRows();
        for (AttResourceVersionDO version : versions) {
            try {
                failUploadAndClean(version.getId(), true);
            } catch (RuntimeException e) {
                log.warn("资源版本 {} 清理失败，将继续重试", version.getId(), e);
            }
        }
    }

    @Scheduled(fixedDelayString = "${att.resource.cleanup-delay-ms:60000}")
    public void cleanDeletedFiles() {
        for (AttResourceVersionDO version : versionMapper.selectPendingStorageDeletes(new Page<>(1, 100, false))) {
            try {
                storage.delete(version.getStoragePath());
                versionMapper.finishStorageDelete(version.getId());
            } catch (RuntimeException e) {
                log.warn("已删除的资源版本 {} 存储清理失败，将继续重试", version.getId(), e);
            }
        }
    }

    private void failUploadAndClean(Long id, boolean scheduled) {
        AttResourceVersionDO version = transaction.execute(status -> {
            AttResourceVersionDO snapshot = versionMapper.selectById(id);
            if (snapshot == null || resourceMapper.selectByIdForUpdate(snapshot.getResourceId()) == null) {
                return null;
            }
            AttResourceVersionDO row = versionMapper.selectById(id);
            if (row == null || "READY".equals(row.getStatus())) {
                return null;
            }
            if ("UPLOADING".equals(row.getStatus())) {
                if (scheduled && row.getCreateTime().toInstant().isAfter(Instant.now().minus(30, ChronoUnit.MINUTES))) {
                    return null;
                }
                versionMapper.update(null, Wrappers.<AttResourceVersionDO>lambdaUpdate()
                        .eq(AttResourceVersionDO::getId, id).set(AttResourceVersionDO::getStatus, "FAILED")
                        .set(AttResourceVersionDO::getValidFlag, true)
                        .set(AttResourceVersionDO::getUpdateTime, new Date()));
            } else if (scheduled && !Boolean.TRUE.equals(row.getValidFlag())) {
                return null;
            }
            return row;
        });
        if (version == null) {
            return;
        }
        storage.delete(version.getStoragePath());
        versionMapper.update(null, Wrappers.<AttResourceVersionDO>lambdaUpdate()
                .eq(AttResourceVersionDO::getId, id).eq(AttResourceVersionDO::getStatus, "FAILED")
                .set(AttResourceVersionDO::getValidFlag, false).set(AttResourceVersionDO::getUpdateTime, new Date()));
    }

    private AttResourceDO lockResource(Long id) {
        AttResourceDO resource = resourceMapper.selectByIdForUpdate(id);
        if (resource == null) {
            throw new ServiceException("att.resource.missingResource", "Resource not found.");
        }
        return resource;
    }

    private AttResourceVersionDO readyVersion(Long id) {
        AttResourceVersionDO version = requireVersion(id);
        access.requireRead(resourceMapper.selectById(version.getResourceId()));
        if (!"READY".equals(version.getStatus())) {
            throw new ServiceException("att.resource.versionNotReady", "The resource version is not ready.");
        }
        return version;
    }

    private AttResourceVersionDO requireVersion(Long id) {
        AttResourceVersionDO version = versionMapper.selectById(id);
        if (version == null) {
            throw new ServiceException("att.resource.missingResourceVersion", "Resource version not found.");
        }
        return version;
    }

    private static Path temporaryFile() {
        try {
            return Files.createTempFile("qdata-resource-", ".jar");
        } catch (IOException e) {
            throw new ServiceException("att.resource.tempFileFailed", "Could not prepare a temporary file for the resource.");
        }
    }

    private static void deleteTemporaryFile(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            log.warn("资源临时文件清理失败：{}", file.getFileName(), e);
        }
    }
}
