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

package tech.qiantong.qdata.module.dm.service.dm.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.YouBianCodeUtil;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.api.dm.dto.DmThemeDomainRespDTO;
import tech.qiantong.qdata.module.dm.api.service.themeDomain.IDmThemeDomainApiService;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.dm.DmThemeDomainMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.service.dataSection.IDmDataSectionService;
import tech.qiantong.qdata.module.dm.service.dm.IDmThemeDomainService;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 主题域管理Service业务层处理
 *
 * @author FXB
 * @date 2026-03-24
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmThemeDomainServiceImpl extends ServiceImpl<DmThemeDomainMapper, DmThemeDomainDO> implements IDmThemeDomainService, IDmThemeDomainApiService {
    @Resource
    private DmThemeDomainMapper dmThemeDomainMapper;
    @Resource
    private IDmDataSectionService dataSectionService;
    @Resource
    private DmEntityMapper entityMapper;
    @Resource
    private DmModelMapper modelMapper;

    private static final Long ROOT_ID = 0L;
    private static final int MAX_DEPTH = 5;
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\u4e00-\\u9fffA-Za-z0-9_-]+$");
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Za-z0-9_]+$");

    @Override
    public List<DmDataSectionDO> getAvailableDataSections() {
        return dataSectionService.getDmDataSectionList().stream()
                .filter(item -> Boolean.TRUE.equals(item.getValidFlag()))
                .sorted(Comparator.comparing(DmDataSectionDO::getId,
                        Comparator.nullsLast(Long::compareTo)))
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<DmThemeDomainDO> getDmThemeDomainPage(DmThemeDomainPageReqVO pageReqVO) {
        return dmThemeDomainMapper.selectPage(pageReqVO);
    }

    private List<DmThemeDomainDO> selectDomains(Long dataSectionId) {
        if (dataSectionId == null) throw new ServiceException("数据板块不能为空");
        return dmThemeDomainMapper.selectList(new LambdaQueryWrapperX<DmThemeDomainDO>()
                .eq(DmThemeDomainDO::getDataSectionId, dataSectionId)
                .eq(DmThemeDomainDO::getDelFlag, false)
                .orderByAsc(DmThemeDomainDO::getLevelCode));
    }

    private void updateValidFlag(DmThemeDomainDO existing, Boolean validFlag, Long parentId) {
        requireDataSection(existing.getDataSectionId());
        if (trimToNull(existing.getLevelCode()) == null) {
            throw new ServiceException("主题域层级编码缺失，无法修改状态");
        }
        if (Boolean.FALSE.equals(validFlag)) {
            if (!Boolean.FALSE.equals(existing.getValidFlag())) {
                Set<Long> affectedIds = selectDomains(existing.getDataSectionId()).stream()
                        .filter(domain -> domain.getLevelCode() != null
                                && domain.getLevelCode().startsWith(existing.getLevelCode()))
                        .map(DmThemeDomainDO::getId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                affectedIds.add(existing.getId());
                if (entityMapper.countReferencedEntitiesInDomains(affectedIds) > 0) {
                    throw new ServiceException("当前主题域或下级主题域中有业务实体被逻辑表或其他实体引用，请先解除引用再下线");
                }
                Long modelCount = modelMapper.selectCount(new LambdaQueryWrapperX<DmModelDO>()
                        .in(DmModelDO::getThemeDomainId, affectedIds)
                        .eq(DmModelDO::getDelFlag, false));
                if (modelCount != null && modelCount > 0) {
                    throw new ServiceException("当前主题域或下级主题域已被逻辑表引用，不能下线");
                }
            }
            dmThemeDomainMapper.updateValidFlag(existing.getDataSectionId(), existing.getLevelCode(), false);
        } else {
            DmThemeDomainDO parent = ROOT_ID.equals(defaultParentId(parentId)) ? null
                    : dmThemeDomainMapper.selectById(parentId);
            if (parent != null && Boolean.FALSE.equals(parent.getValidFlag())) {
                throw new ServiceException("须先启用父级");
            }
        }
    }

    private DmDataSectionDO requireDataSection(Long dataSectionId) {
        if (dataSectionId == null) throw new ServiceException("数据板块不能为空");
        DmDataSectionDO dataSection = dataSectionService.getDmDataSectionById(dataSectionId);
        if (dataSection == null) {
            throw new ServiceException("数据板块不存在或已删除");
        }
        return dataSection;
    }

    private DmThemeDomainDO requireDomainInDataSection(
            Long id, Long dataSectionId, List<DmThemeDomainDO> allDomains) {
        return allDomains.stream()
                .filter(item -> Objects.equals(item.getId(), id))
                .filter(item -> Objects.equals(item.getDataSectionId(), dataSectionId))
                .findFirst()
                .orElseThrow(() -> new ServiceException("上级主题域不存在或不属于当前数据板块"));
    }

    private void validateParent(Long parentId, Long dataSectionId, Long currentId,
                                List<DmThemeDomainDO> allDomains) {
        Long actualParentId = defaultParentId(parentId);
        if (ROOT_ID.equals(actualParentId)) {
            return;
        }
        if (Objects.equals(actualParentId, currentId)) {
            throw new ServiceException("修改上级时不能选择当前主题域自身");
        }
        requireDomainInDataSection(actualParentId, dataSectionId, allDomains);
        if (currentId != null) {
            Set<Long> descendants = new HashSet<>();
            collectDescendantIds(allDomains, currentId, descendants);
            if (descendants.contains(actualParentId)) {
                throw new ServiceException("修改上级时不能选择当前主题域的下级");
            }
        }
    }

    private void validateUnique(DmThemeDomainSaveReqVO reqVO, Long currentId,
                                List<DmThemeDomainDO> allDomains) {
        String normalizedName = normalizeForCompare(reqVO.getName());
        String normalizedCode = normalizeForCompare(reqVO.getCode());
        for (DmThemeDomainDO domain : allDomains) {
            if (Objects.equals(domain.getId(), currentId)) {
                continue;
            }
            if (normalizedName.equals(normalizeForCompare(domain.getName()))) {
                throw new ServiceException("当前数据板块下主题域名称已存在");
            }
            if (normalizedCode.equals(normalizeForCompare(domain.getCode()))) {
                throw new ServiceException("当前数据板块下主题域编码已存在");
            }
        }
    }

    private int calculateParentDepth(Long parentId, List<DmThemeDomainDO> allDomains) {
        Map<Long, DmThemeDomainDO> domainMap = allDomains.stream()
                .collect(Collectors.toMap(DmThemeDomainDO::getId,
                        item -> item, (left, right) -> left));
        Long currentId = defaultParentId(parentId);
        int depth = 0;
        Set<Long> visited = new HashSet<>();
        while (!ROOT_ID.equals(currentId)) {
            if (!visited.add(currentId)) {
                throw new ServiceException("主题域层级数据存在循环");
            }
            DmThemeDomainDO current = domainMap.get(currentId);
            if (current == null) {
                throw new ServiceException("上级主题域不存在或不属于当前数据板块");
            }
            depth++;
            currentId = defaultParentId(current.getParentId());
        }
        return depth;
    }

    private String createLevelCode(Long parentId, Long currentId,
                                   List<DmThemeDomainDO> allDomains) {
        Long actualParentId = defaultParentId(parentId);
        List<DmThemeDomainDO> siblings = allDomains.stream()
                .filter(item -> Objects.equals(defaultParentId(item.getParentId()), actualParentId))
                .filter(item -> !Objects.equals(item.getId(), currentId))
                .filter(item -> item.getLevelCode() != null && !item.getLevelCode().isEmpty())
                .sorted(Comparator.comparing(DmThemeDomainDO::getLevelCode).reversed())
                .collect(Collectors.toList());
        if (!siblings.isEmpty()) {
            return YouBianCodeUtil.getNextYouBianCode(siblings.get(0).getLevelCode());
        }
        if (ROOT_ID.equals(actualParentId)) {
            return YouBianCodeUtil.getNextYouBianCode(null);
        }
        DmThemeDomainDO parent = allDomains.stream()
                .filter(item -> Objects.equals(item.getId(), actualParentId))
                .findFirst()
                .orElseThrow(() -> new ServiceException("上级主题域不存在或不属于当前数据板块"));
        if (parent.getLevelCode() == null || parent.getLevelCode().isEmpty()) {
            throw new ServiceException("上级主题域层级编码缺失");
        }
        return YouBianCodeUtil.getSubYouBianCode(parent.getLevelCode(), null);
    }

    private void validateFields(DmThemeDomainSaveReqVO reqVO) {
        if (reqVO.getName() == null) {
            throw new ServiceException("主题域名称不能为空");
        }
        if (reqVO.getName().length() > 64) {
            throw new ServiceException("主题域名称不能超过64个字符");
        }
        if (!NAME_PATTERN.matcher(reqVO.getName()).matches()) {
            throw new ServiceException("主题域名称仅支持中文、英文字母、数字、下划线和短横线");
        }
        if (reqVO.getCode() == null) {
            throw new ServiceException("主题域编码不能为空");
        }
        if (reqVO.getCode().length() > 64) {
            throw new ServiceException("主题域编码不能超过64个字符");
        }
        if (!CODE_PATTERN.matcher(reqVO.getCode()).matches()) {
            throw new ServiceException("主题域编码仅支持英文字母、数字和下划线");
        }
        if (reqVO.getEngName() == null || !reqVO.getEngName().matches("^[A-Za-z]+$")) {
            throw new ServiceException("英文缩写不能为空且仅支持英文字母");
        }
        if (exceeds(reqVO.getEngName(), 15)) {
            throw new ServiceException("英文缩写不能超过15个字符");
        }
        if (reqVO.getOwnerUserId() == null) {
            throw new ServiceException("请选择负责人");
        }
        if (exceeds(reqVO.getOwnerUserContactNumber(), 32)) {
            throw new ServiceException("联系方式不能超过32个字符");
        }
        if (exceeds(reqVO.getDescription(), 256)) {
            throw new ServiceException("描述不能超过256个字符");
        }
    }

    private void normalizeRequest(DmThemeDomainSaveReqVO reqVO) {
        reqVO.setParentId(defaultParentId(reqVO.getParentId()));
        reqVO.setName(trimToNull(reqVO.getName()));
        reqVO.setCode(trimToNull(reqVO.getCode()));
        reqVO.setEngName(trimToNull(reqVO.getEngName()));
        reqVO.setOwnerUserContactNumber(trimToNull(reqVO.getOwnerUserContactNumber()));
        reqVO.setDescription(trimToNull(reqVO.getDescription()));
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static boolean exceeds(String value, int maxLength) {
        return value != null && value.length() > maxLength;
    }

    private static Long defaultParentId(Long parentId) {
        return parentId == null ? ROOT_ID : parentId;
    }

    private static void collectDescendantIds(List<DmThemeDomainDO> domains,
                                             Long parentId, Set<Long> result) {
        for (DmThemeDomainDO domain : domains) {
            if (Objects.equals(defaultParentId(domain.getParentId()), parentId)
                    && result.add(domain.getId())) {
                collectDescendantIds(domains, domain.getId(), result);
            }
        }
    }

    static String normalizeForCompare(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    static int calculateSubtreeHeight(List<DmThemeDomainDO> domains, Long rootId) {
        Map<Long, List<Long>> childrenByParent = new HashMap<>();
        for (DmThemeDomainDO domain : domains) {
            childrenByParent.computeIfAbsent(defaultParentId(domain.getParentId()),
                    key -> new ArrayList<>()).add(domain.getId());
        }
        return calculateSubtreeHeight(childrenByParent, rootId, new HashSet<>());
    }

    private static int calculateSubtreeHeight(Map<Long, List<Long>> childrenByParent,
                                              Long rootId, Set<Long> path) {
        if (!path.add(rootId)) {
            throw new ServiceException("主题域层级数据存在循环");
        }
        int childHeight = 0;
        for (Long childId : childrenByParent.getOrDefault(rootId, Collections.emptyList())) {
            childHeight = Math.max(childHeight,
                    calculateSubtreeHeight(childrenByParent, childId, path));
        }
        path.remove(rootId);
        return childHeight + 1;
    }

    static String replaceLevelCodePrefix(String levelCode, String oldPrefix, String newPrefix) {
        if (levelCode == null || oldPrefix == null || oldPrefix.isEmpty()
                || newPrefix == null || !levelCode.startsWith(oldPrefix)) {
            throw new ServiceException("主题域下级层级编码缺失或不一致，无法调整上级");
        }
        return newPrefix + levelCode.substring(oldPrefix.length());
    }

    static boolean matchesKeyword(DmThemeDomainDO domain, String keyword) {
        String normalizedKeyword = normalizeForCompare(keyword);
        if (normalizedKeyword.isEmpty()) {
            return true;
        }
        return normalizeForCompare(domain.getName()).contains(normalizedKeyword)
                || normalizeForCompare(domain.getCode()).contains(normalizedKeyword)
                || normalizeForCompare(domain.getEngName()).contains(normalizedKeyword);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDmThemeDomain(DmThemeDomainSaveReqVO createReqVO) {
        requireDataSection(createReqVO.getDataSectionId());
        normalizeRequest(createReqVO);
        validateFields(createReqVO);
        List<DmThemeDomainDO> allDomains = selectDomains(createReqVO.getDataSectionId());
        validateParent(createReqVO.getParentId(), createReqVO.getDataSectionId(), null, allDomains);
        validateUnique(createReqVO, null, allDomains);

        int parentDepth = calculateParentDepth(createReqVO.getParentId(), allDomains);
        if (parentDepth + 1 > MAX_DEPTH) {
            throw new ServiceException("主题域最多支持5层");
        }

        DmThemeDomainDO domain =
                BeanUtils.toBean(createReqVO, DmThemeDomainDO.class);
        domain.setLevelCode(createLevelCode(createReqVO.getParentId(), null, allDomains));
        domain.setValidFlag(createReqVO.getValidFlag() == null || createReqVO.getValidFlag());
        domain.setDelFlag(false);
        dmThemeDomainMapper.insert(domain);
        return domain.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateDmThemeDomain(DmThemeDomainSaveReqVO updateReqVO) {
        if (updateReqVO.getId() == null) {
            throw new ServiceException("主题域ID不能为空");
        }
        DmThemeDomainDO existing = dmThemeDomainMapper.selectById(updateReqVO.getId());
        if (existing == null) {
            throw new ServiceException("主题域不存在或已删除");
        }
        // 原 PUT 接口的状态开关只传 ID、上级和状态，继续兼容此契约。
        boolean statusOnly = updateReqVO.getName() == null && updateReqVO.getCode() == null
                && updateReqVO.getEngName() == null && updateReqVO.getOwnerUserId() == null
                && updateReqVO.getOwnerUserContactNumber() == null && updateReqVO.getDescription() == null
                && updateReqVO.getDataLayerId() == null && updateReqVO.getRemark() == null;
        if (statusOnly && updateReqVO.getValidFlag() != null) {
            if (updateReqVO.getDataSectionId() != null
                    && !Objects.equals(existing.getDataSectionId(), updateReqVO.getDataSectionId())) {
                throw new ServiceException("创建后不允许修改所属数据板块");
            }
            updateValidFlag(existing, updateReqVO.getValidFlag(), existing.getParentId());
            DmThemeDomainDO status = new DmThemeDomainDO();
            status.setId(existing.getId());
            status.setValidFlag(updateReqVO.getValidFlag());
            return dmThemeDomainMapper.updateById(status);
        }
        if (!Objects.equals(existing.getDataSectionId(), updateReqVO.getDataSectionId())) {
            throw new ServiceException("创建后不允许修改所属数据板块");
        }

        requireDataSection(updateReqVO.getDataSectionId());
        normalizeRequest(updateReqVO);
        validateFields(updateReqVO);
        List<DmThemeDomainDO> allDomains = selectDomains(updateReqVO.getDataSectionId());
        validateParent(updateReqVO.getParentId(), updateReqVO.getDataSectionId(),
                updateReqVO.getId(), allDomains);
        validateUnique(updateReqVO, updateReqVO.getId(), allDomains);

        int subtreeHeight = calculateSubtreeHeight(allDomains, updateReqVO.getId());
        int parentDepth = calculateParentDepth(updateReqVO.getParentId(), allDomains);
        if (parentDepth + subtreeHeight > MAX_DEPTH) {
            throw new ServiceException("调整上级后主题域层级将超过5层");
        }

        boolean parentChanged = !Objects.equals(defaultParentId(existing.getParentId()),
                defaultParentId(updateReqVO.getParentId()));
        String oldLevelCode = existing.getLevelCode();
        String newLevelCode = oldLevelCode;
        if (parentChanged) {
            if (oldLevelCode == null || oldLevelCode.isEmpty()) {
                throw new ServiceException("主题域层级编码缺失，无法调整上级");
            }
            newLevelCode = createLevelCode(updateReqVO.getParentId(), updateReqVO.getId(), allDomains);
        }

        if (updateReqVO.getValidFlag() != null) {
            updateValidFlag(existing, updateReqVO.getValidFlag(), updateReqVO.getParentId());
        }

        DmThemeDomainDO updateDomain =
                BeanUtils.toBean(updateReqVO, DmThemeDomainDO.class);
        updateDomain.setLevelCode(newLevelCode);
        // 默认更新忽略 null；完整表单清空联系方式和描述时显式写入空值。
        int result = dmThemeDomainMapper.update(updateDomain,
                Wrappers.<DmThemeDomainDO>lambdaUpdate()
                        .eq(DmThemeDomainDO::getId, updateDomain.getId())
                        .set(updateReqVO.getOwnerUserContactNumber() == null,
                                DmThemeDomainDO::getOwnerUserContactNumber, null)
                        .set(updateReqVO.getDescription() == null, DmThemeDomainDO::getDescription, null));

        if (parentChanged) {
            Set<Long> descendantIds = new HashSet<>();
            collectDescendantIds(allDomains, updateReqVO.getId(), descendantIds);
            List<DmThemeDomainDO> descendants = allDomains.stream()
                    .filter(item -> descendantIds.contains(item.getId()))
                    .collect(Collectors.toList());
            for (DmThemeDomainDO descendant : descendants) {
                descendant.setLevelCode(replaceLevelCodePrefix(
                        descendant.getLevelCode(), oldLevelCode, newLevelCode));
            }
            for (DmThemeDomainDO descendant : descendants) {
                DmThemeDomainDO moved = new DmThemeDomainDO();
                moved.setId(descendant.getId());
                moved.setLevelCode(descendant.getLevelCode());
                if (dmThemeDomainMapper.updateById(moved) == 0) {
                    throw new ServiceException("主题域下级层级编码更新失败");
                }
            }
        }
        return result;
    }

    @Override
    public int removeDmThemeDomain(Collection<Long> idList) {
        for (Long id : idList) {
            if (dmThemeDomainMapper.selectById(id) == null) {
                throw new ServiceException("主题域不存在或已删除");
            }
            Long childCount = dmThemeDomainMapper.selectCount(new LambdaQueryWrapperX<DmThemeDomainDO>()
                    .eq(DmThemeDomainDO::getParentId, id));
            if (childCount != null && childCount > 0) {
                throw new ServiceException("存在子主题域，不能删除");
            }
            Long entityCount = entityMapper.selectCount(new LambdaQueryWrapperX<DmEntityDO>()
                    .eq(DmEntityDO::getThemeDomainId, id));
            if (entityCount != null && entityCount > 0) {
                throw new ServiceException("存在业务实体引用，不能删除");
            }
        }
        return dmThemeDomainMapper.deleteBatchIds(idList);
    }

    @Override
    public DmThemeDomainDO getDmThemeDomainById(Long id) {
        MPJLambdaWrapperX<DmThemeDomainDO> lambdaWrapper = new MPJLambdaWrapperX<>();

        lambdaWrapper.selectAll(DmThemeDomainDO.class)
                .select("u.NICK_NAME AS ownerUserName", "u.PHONENUMBER AS ownerUserPhoneNumber",
                        "COALESCE(cu.PHONENUMBER, cb.PHONENUMBER) AS createUserContactNumber")
                .leftJoin("SYSTEM_USER u on t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cu on t.CREATOR_ID = cu.USER_ID AND cu.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cb on t.CREATOR_ID IS NULL AND t.CREATE_BY = cb.NICK_NAME AND cb.DEL_FLAG = '0'")
                .select("dataSection.NAME AS dataSectionName", "dataSection.ICON AS dataSectionIcon")
                .leftJoin("DM_DATA_SECTION dataSection on t.DATA_SECTION_ID = dataSection.ID AND dataSection.DEL_FLAG = '0'")
                .eq(DmThemeDomainDO::getId, id);
        DmThemeDomainDO themeDomain = dmThemeDomainMapper.selectOne(lambdaWrapper);
//        if (themeDomain == null) {
//            throw new ServiceException("主题域不存在或已删除");
//        }
        return themeDomain;
    }

    @Override
    public List<DmThemeDomainDO> getDmThemeDomainList() {
        return dmThemeDomainMapper.selectList();
    }

    @Override
    public Map<Long, DmThemeDomainDO> getDmThemeDomainMap() {
        List<DmThemeDomainDO> dmThemeDomainList = dmThemeDomainMapper.selectList();
        return dmThemeDomainList.stream()
                .collect(Collectors.toMap(DmThemeDomainDO::getId, dmThemeDomainDO -> dmThemeDomainDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing));
    }


    /**
     * 导入主题域管理数据
     *
     * @param importExcelList 主题域管理数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importDmThemeDomain(List<DmThemeDomainRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (DmThemeDomainRespVO respVO : importExcelList) {
            try {
                DmThemeDomainDO dmThemeDomainDO = BeanUtils.toBean(respVO, DmThemeDomainDO.class);
                Long dmThemeDomainId = respVO.getId();
                if (isUpdateSupport) {
                    if (dmThemeDomainId != null) {
                        DmThemeDomainDO existingDmThemeDomain = dmThemeDomainMapper.selectById(dmThemeDomainId);
                        if (existingDmThemeDomain != null) {
                            dmThemeDomainMapper.updateById(dmThemeDomainDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + dmThemeDomainId + " 的主题域管理记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + dmThemeDomainId + " 的主题域管理记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<DmThemeDomainDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", dmThemeDomainId);
                    DmThemeDomainDO existingDmThemeDomain = dmThemeDomainMapper.selectOne(queryWrapper);
                    if (existingDmThemeDomain == null) {
                        dmThemeDomainMapper.insert(dmThemeDomainDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + dmThemeDomainId + " 的主题域管理记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + dmThemeDomainId + " 的主题域管理记录已存在。");
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = "数据导入失败，错误信息：" + e.getMessage();
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            resultMsg.append("很抱歉，导入失败！共 ").append(failureNum).append(" 条数据格式不正确，错误如下：");
            resultMsg.append("<br/>").append(String.join("<br/>", failureMessages));
            throw new ServiceException(resultMsg.toString());
        } else {
            resultMsg.append("恭喜您，数据已全部导入成功！共 ").append(successNum).append(" 条。");
        }
        return resultMsg.toString();
    }

    @Override
    public List<DmThemeDomainDO> getDmThemeDomainList(DmThemeDomainPageReqVO reqVO) {
        MPJLambdaWrapperX<DmThemeDomainDO> lambdaWrapper = new MPJLambdaWrapperX<>();

        lambdaWrapper.selectAll(DmThemeDomainDO.class)
                .select("(SELECT COUNT(businessEntity.ID) FROM DM_ENTITY businessEntity WHERE businessEntity.THEME_DOMAIN_ID = t.id AND businessEntity.DEL_FLAG = '0') AS entityCount")
                .select("u.NICK_NAME AS ownerUserName", "u.PHONENUMBER AS ownerUserPhoneNumber",
                        "COALESCE(cu.PHONENUMBER, cb.PHONENUMBER) AS createUserContactNumber", "layer.name AS dataLayerName",
                        "dataSection.NAME AS dataSectionName", "dataSection.ICON AS dataSectionIcon")
                .leftJoin("DM_DATA_SECTION dataSection on t.DATA_SECTION_ID = dataSection.ID AND dataSection.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER u on t.OWNER_USER_ID = u.USER_ID AND u.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cu on t.CREATOR_ID = cu.USER_ID AND cu.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cb on t.CREATOR_ID IS NULL AND t.CREATE_BY = cb.NICK_NAME AND cb.DEL_FLAG = '0'")
                .leftJoin(DmDataLayerDO.class, "layer", DmDataLayerDO::getId, DmThemeDomainDO::getDataLayerId);

        lambdaWrapper.eqIfPresent(DmThemeDomainDO::getDataSectionId, reqVO.getDataSectionId())
                .eqIfPresent(DmThemeDomainDO::getCode, reqVO.getCode())
                .likeIfPresent(DmThemeDomainDO::getName, reqVO.getName())
                .likeIfPresent(DmThemeDomainDO::getEngName, reqVO.getEngName())
                .eqIfPresent(DmThemeDomainDO::getParentId, reqVO.getParentId())
                .eqIfPresent(DmThemeDomainDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(DmThemeDomainDO::getDataLayerId, reqVO.getDataLayerId())
                .likeIfPresent(DmThemeDomainDO::getDescription, reqVO.getDescription())
                .eqIfPresent(DmThemeDomainDO::getCreateTime, reqVO.getCreateTime())
                .eq(reqVO.getValidFlag() != null, DmThemeDomainDO::getValidFlag, reqVO.getValidFlag())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(DmThemeDomainDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderByDesc(DmThemeDomainDO::getCreateTime);
        List<DmThemeDomainDO> rows = dmThemeDomainMapper.selectList(lambdaWrapper);
        if (trimToNull(reqVO.getKeyword()) == null) return rows;
        // 沿用命中子节点保留祖先的规则，但保持旧 /list 平铺数组契约。
        Map<Long, DmThemeDomainDO> domainMap = rows.stream().collect(Collectors.toMap(
                DmThemeDomainDO::getId, item -> item, (left, right) -> left));
        Set<Long> matchedIds = new HashSet<>();
        for (DmThemeDomainDO row : rows) {
            if (!matchesKeyword(row, reqVO.getKeyword())) continue;
            DmThemeDomainDO current = row;
            Set<Long> path = new HashSet<>();
            while (current != null) {
                if (!path.add(current.getId())) throw new ServiceException("主题域层级数据存在循环");
                matchedIds.add(current.getId());
                current = domainMap.get(current.getParentId());
            }
        }
        return rows.stream().filter(item -> matchedIds.contains(item.getId())).collect(Collectors.toList());
    }

    @Override
    public String createCode(Long parentId, String parentCode) {
        Long actualParentId = defaultParentId(parentId);
        DmThemeDomainDO parent = ROOT_ID.equals(actualParentId) ? null : dmThemeDomainMapper.selectById(actualParentId);
        if (!ROOT_ID.equals(actualParentId) && parent == null) throw new ServiceException("上级主题域不存在或已删除");
        List<DmThemeDomainDO> domains = parent == null ? dmThemeDomainMapper.selectList()
                : selectDomains(parent.getDataSectionId());
        return createLevelCode(actualParentId, null, domains);
    }

    @Override
    public void changeCodeByPid(Long pid, String parentCode) {
        DmThemeDomainDO parent = dmThemeDomainMapper.selectById(pid);
        if (parent == null) throw new ServiceException("上级主题域不存在或已删除");
        requireDataSection(parent.getDataSectionId());
        List<DmThemeDomainDO> domains = selectDomains(parent.getDataSectionId());
        for (DmThemeDomainDO child : domains) {
            if (!Objects.equals(defaultParentId(child.getParentId()), pid)) continue;
            String oldPrefix = child.getLevelCode();
            if (trimToNull(oldPrefix) == null) throw new ServiceException("主题域层级编码缺失，无法调整上级");
            String newPrefix = createLevelCode(pid, child.getId(), domains);
            Set<Long> descendants = new HashSet<>();
            collectDescendantIds(domains, child.getId(), descendants);
            descendants.add(child.getId());
            for (DmThemeDomainDO domain : domains) {
                if (!descendants.contains(domain.getId())) continue;
                domain.setLevelCode(replaceLevelCodePrefix(domain.getLevelCode(), oldPrefix, newPrefix));
                DmThemeDomainDO moved = new DmThemeDomainDO();
                moved.setId(domain.getId());
                moved.setLevelCode(domain.getLevelCode());
                dmThemeDomainMapper.updateById(moved);
            }
        }
    }

    @Override
    public List<DmThemeDomainRespDTO> listValid() {
        // 按创建时间倒序，保证主题域节点在目录树中的子节点顺序稳定（最新创建的排在前面）
        List<DmThemeDomainDO> dataSectionList = this.list(Wrappers.lambdaQuery(DmThemeDomainDO.class)
                .eq(DmThemeDomainDO::getValidFlag, "1")
                .orderByDesc(DmThemeDomainDO::getCreateTime));
        return BeanUtils.toBean(dataSectionList, DmThemeDomainRespDTO.class);
    }

    @Override
    public List<TreeData> getTreeData(String type) {
        //获取所有开启的数据
        MPJLambdaWrapperX<DmThemeDomainDO> lambdaWrapper = new MPJLambdaWrapperX<>();
        lambdaWrapper.selectAll(DmThemeDomainDO.class)
                .eq(DmThemeDomainDO::getValidFlag, true);
        String statisticsSql = null;
        if (StringUtils.isNotBlank(type)) {
            switch (type) {
                case "1":
                    statisticsSql = "(SELECT COUNT(1) FROM DA_ASSET a WHERE t.ID = a.THEME_DOMAIN_ID) AS num";
                    break;
            }
            if (StringUtils.isNotBlank(statisticsSql)) {
                lambdaWrapper.select(statisticsSql);
            }
        }
        List<DmThemeDomainDO> list = baseMapper.selectList(lambdaWrapper);

        //组装业务分类树
        Map<Long, TreeData> treeDataMap = list.stream()
                .collect(Collectors.toMap(k -> k.getId(), v -> TreeData.builder()
                        .id(v.getId())
                        .parentId(v.getParentId())
                        .name(v.getName())
                        .type("3")
                        .otherData(JSONObject.of(
                                "code", v.getCode(),
                                "engName", v.getEngName(),
                                "num", v.getNum()))
                        .build()));

        for (TreeData treeData : treeDataMap.values()) {
            TreeData parent = treeDataMap.get(treeData.getParentId());
            if (parent != null) {
                List<TreeData> children = parent.getChildren();
                if (children == null) {
                    children = new ArrayList<>();
                    parent.setChildren(children);
                }
                children.add(treeData);
            }
        }
        return treeDataMap.values()
                .stream()
                .filter(treeData -> treeData.getParentId() == 0)
                .collect(Collectors.toList());
    }
}
