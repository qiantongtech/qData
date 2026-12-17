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

package tech.qiantong.qdata.module.att.service.project.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import tech.qiantong.qdata.common.core.domain.entity.SysRole;
import tech.qiantong.qdata.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.att.controller.admin.project.vo.AttProjectUserRelPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.project.vo.AttProjectUserRelRespVO;
import tech.qiantong.qdata.module.att.controller.admin.project.vo.AttProjectUserRelSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.project.AttProjectUserRelDO;
import tech.qiantong.qdata.module.att.dal.mapper.project.AttProjectUserRelMapper;
import tech.qiantong.qdata.module.att.service.project.IAttProjectUserRelService;
import tech.qiantong.qdata.module.system.domain.SysUserRole;
import tech.qiantong.qdata.module.system.mapper.SysRoleMapper;
import tech.qiantong.qdata.module.system.mapper.SysUserMapper;
import tech.qiantong.qdata.module.system.mapper.SysUserRoleMapper;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Project-User Relationship Service business layer processing
 *
 * @author qdata
 * @date 2025-02-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class AttProjectUserRelServiceImpl extends ServiceImpl<AttProjectUserRelMapper, AttProjectUserRelDO> implements IAttProjectUserRelService {
    @Resource
    private AttProjectUserRelMapper attProjectUserRelMapper;
    @Resource
    private SysUserRoleMapper sysUserRoleMapper;
    @Resource
    private SysRoleMapper sysRoleMapper;
    @Resource
    private SysUserMapper sysUserMapper;

    @Override
    public PageResult<AttProjectUserRelDO> getAttProjectUserRelPage(AttProjectUserRelPageReqVO pageReqVO) {
        return attProjectUserRelMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createAttProjectUserRel(AttProjectUserRelSaveReqVO createReqVO) {
        AttProjectUserRelDO dictType = BeanUtils.toBean(createReqVO, AttProjectUserRelDO.class);
        attProjectUserRelMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateAttProjectUserRel(AttProjectUserRelSaveReqVO updateReqVO) {
        // Validate

        // Update project-user relationship
        AttProjectUserRelDO updateObj = BeanUtils.toBean(updateReqVO, AttProjectUserRelDO.class);
        return attProjectUserRelMapper.updateById(updateObj);
    }

    @Override
    public int updateUserListAndRoleList(AttProjectUserRelSaveReqVO updateReqVO) {
        List<Long> adminRoleIds = getProjectAdminRoleIds(updateReqVO.getProjectId());
        boolean currentIsAdmin = sysUserRoleMapper.getUserRoleByRoleId(updateReqVO.getUserId()).stream()
                .anyMatch(rel -> adminRoleIds.contains(rel.getRoleId()));
        boolean remainsAdmin = updateReqVO.getRoleIdList() != null && updateReqVO.getRoleIdList().stream()
                .anyMatch(adminRoleIds::contains);
        if (currentIsAdmin && !remainsAdmin && getProjectAdminUserIds(updateReqVO.getProjectId()).size() <= 1) {
            throw new ServiceException("att.error.project.admin.required", "项目至少需要保留一名项目管理员");
        }

        // Update project-user relationship
        SysRole sysRole = new SysRole();
        sysRole.setProjectId(updateReqVO.getProjectId());
        List<SysRole> sysRoleList = sysRoleMapper.selectRoleList(sysRole);

        List<SysUserRole> sysUserRoleList = new ArrayList<>();
        for (SysRole role : sysRoleList) {
            SysUserRole sysUserRole = new SysUserRole();
            sysUserRole.setUserId(updateReqVO.getUserId());
            sysUserRole.setRoleId(role.getRoleId());
            sysUserRoleList.add(sysUserRole);
        }
        sysUserRoleMapper.deleteUserRoleList(sysUserRoleList);

        List<SysUserRole> userRoleList = new ArrayList<>();
        for (Long roleId : updateReqVO.getRoleIdList()) {
            SysUserRole sysUserRole = new SysUserRole();
            sysUserRole.setUserId(updateReqVO.getUserId());
            sysUserRole.setRoleId(roleId);
            userRoleList.add(sysUserRole);
        }
        if (!userRoleList.isEmpty()){
            sysUserRoleMapper.batchUserRole(userRoleList);
        }

        AttProjectUserRelDO updateObj = BeanUtils.toBean(updateReqVO, AttProjectUserRelDO.class);
        return attProjectUserRelMapper.updateById(updateObj);
    }

    @Override
    public int removeAttProjectUserRel(Collection<Long> idList) {
        QueryWrapper<AttProjectUserRelDO> projectWrapper = new QueryWrapper<>();
        projectWrapper.in(!CollectionUtils.isEmpty(idList), "id", idList);
        List<AttProjectUserRelDO> attProjectUserRelDOList = attProjectUserRelMapper.selectList(projectWrapper);
        if (attProjectUserRelDOList.isEmpty()) {
            return 0;
        }
        List<Long> userId = attProjectUserRelDOList.stream().map(AttProjectUserRelDO::getUserId).collect(Collectors.toList());
        Long projectId = attProjectUserRelDOList.get(0).getProjectId();
        Set<Long> adminUserIds = getProjectAdminUserIds(projectId);
        long deletingAdminCount = userId.stream().distinct().filter(adminUserIds::contains).count();
        if (!adminUserIds.isEmpty() && deletingAdminCount >= adminUserIds.size()) {
            throw new ServiceException("att.error.project.admin.required", "项目至少需要保留一名项目管理员");
        }
        List<SysUserRole> byUserIdList = sysUserRoleMapper.getByUserIdList(userId);
        SysRole sysRole = new SysRole();
        sysRole.setProjectId(projectId);
        List<SysRole> sysRoleList = sysRoleMapper.selectRoleList(sysRole);
        List<Long> roleIdList = sysRoleList.stream().map(SysRole::getRoleId).collect(Collectors.toList());
        List<SysUserRole> userRoleList = new ArrayList<>();
        for (SysUserRole sysUserRole : byUserIdList) {
            if (roleIdList.contains(sysUserRole.getRoleId())) {
                userRoleList.add(sysUserRole);
            }
        }
        if (!userRoleList.isEmpty()){
            sysUserRoleMapper.deleteUserRoleList(userRoleList);
        }
        // Batch delete project-user relationship
        return attProjectUserRelMapper.deleteBatchIds(idList);
    }

    private List<Long> getProjectAdminRoleIds(Long projectId) {
        SysRole query = new SysRole();
        query.setProjectId(projectId);
        return sysRoleMapper.selectRoleList(query).stream()
                .filter(role -> "gly".equals(role.getRoleKey()))
                .map(SysRole::getRoleId)
                .collect(Collectors.toList());
    }

    private Set<Long> getProjectAdminUserIds(Long projectId) {
        List<Long> memberUserIds = attProjectUserRelMapper.selectList(
                new QueryWrapper<AttProjectUserRelDO>().eq("PROJECT_ID", projectId)
        ).stream().map(AttProjectUserRelDO::getUserId).distinct().collect(Collectors.toList());
        List<Long> adminRoleIds = getProjectAdminRoleIds(projectId);
        if (memberUserIds.isEmpty() || adminRoleIds.isEmpty()) {
            return Collections.emptySet();
        }
        return sysUserRoleMapper.getByUserIdList(memberUserIds).stream()
                .filter(rel -> adminRoleIds.contains(rel.getRoleId()))
                .map(SysUserRole::getUserId)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean willRemoveAllMembers(Collection<Long> idList) {
        if (CollUtil.isEmpty(idList)) {
            throw new ServiceException("请选择要移除的成员");
        }
        List<AttProjectUserRelDO> selected = attProjectUserRelMapper.selectBatchIds(idList);
        if (CollUtil.isEmpty(selected)) {
            throw new ServiceException("成员记录已变更，请刷新后重试");
        }
        Long projectId = selected.get(0).getProjectId();
        if (projectId == null || selected.stream().anyMatch(rel -> !projectId.equals(rel.getProjectId()))) {
            throw new ServiceException("请仅选择同一项目的成员");
        }
        return attProjectUserRelMapper.selectCount(new QueryWrapper<AttProjectUserRelDO>()
                .eq("project_id", projectId).notIn("id", idList)) == 0;
    }

    @Override
    public AttProjectUserRelDO getAttProjectUserRelById(Long id) {
        return attProjectUserRelMapper.selectById(id);
    }

    @Override
    public List<AttProjectUserRelDO> getAttProjectUserRelList() {
        return attProjectUserRelMapper.selectList();
    }

    @Override
    public Map<Long, AttProjectUserRelDO> getAttProjectUserRelMap() {
        List<AttProjectUserRelDO> attProjectUserRelList = attProjectUserRelMapper.selectList();
        return attProjectUserRelList.stream()
                .collect(Collectors.toMap(
                        AttProjectUserRelDO::getId,
                        attProjectUserRelDO -> attProjectUserRelDO,
                        // Keep existing values
                        (existing, replacement) -> existing
                ));
    }


    /**
     * Import project-user relationship data
     *
     * @param importExcelList project-user relationship data list
     * @param isUpdateSupport Whether to support update; if already exists, update the data
     * @param operName Operator
     * @return Result
     */
    @Override
    public String importAttProjectUserRel(List<AttProjectUserRelRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("att.error.import.empty", "导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (AttProjectUserRelRespVO respVO : importExcelList) {
            try {
                AttProjectUserRelDO attProjectUserRelDO = BeanUtils.toBean(respVO, AttProjectUserRelDO.class);
                Long attProjectUserRelId = respVO.getId();
                if (isUpdateSupport) {
                    if (attProjectUserRelId != null) {
                        AttProjectUserRelDO existingAttProjectUserRel = attProjectUserRelMapper.selectById(attProjectUserRelId);
                        if (existingAttProjectUserRel != null) {
                            attProjectUserRelMapper.updateById(attProjectUserRelDO);
                            successNum++;
                            successMessages.add(MessageUtils.messageWithFallback("att.import.update.success",
                                    "数据Update 成功，ID为 " + attProjectUserRelId + " 的项目与用户关联关系记录。", attProjectUserRelId, "项目与用户关联关系"));
                        } else {
                            failureNum++;
                            failureMessages.add(MessageUtils.messageWithFallback("att.import.update.fail",
                                    "数据Update 失败，ID为 " + attProjectUserRelId + " 的项目与用户关联关系记录不存在。", attProjectUserRelId, "项目与用户关联关系"));
                        }
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("att.import.update.id.missing",
                                "数据Update 失败，某条记录的ID不存在。"));
                    }
                } else {
                    QueryWrapper<AttProjectUserRelDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", attProjectUserRelId);
                    AttProjectUserRelDO existingAttProjectUserRel = attProjectUserRelMapper.selectOne(queryWrapper);
                    if (existingAttProjectUserRel == null) {
                        attProjectUserRelMapper.insert(attProjectUserRelDO);
                        successNum++;
                        successMessages.add(MessageUtils.messageWithFallback("att.import.insert.success",
                                "数据插入成功，ID为 " + attProjectUserRelId + " 的项目与用户关联关系记录。", attProjectUserRelId, "项目与用户关联关系"));
                    } else {
                        failureNum++;
                        failureMessages.add(MessageUtils.messageWithFallback("att.import.insert.fail",
                                "数据插入失败，ID为 " + attProjectUserRelId + " 的项目与用户关联关系记录已存在。", attProjectUserRelId, "项目与用户关联关系"));
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = MessageUtils.messageWithFallback("att.import.error.detail",
                "数据导入失败，错误信息：" + e.getMessage(), e.getMessage());
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            String failureDetails = String.join("<br/>", failureMessages);
            resultMsg.append(MessageUtils.messageWithFallback("att.import.result.fail",
                    "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：<br/>" + failureDetails,
                    failureNum, failureDetails));
            throw new ServiceException("att.error.import.fail", resultMsg.toString(), resultMsg.toString());
        } else {
            resultMsg.append(MessageUtils.messageWithFallback("att.import.result.success",
                    "恭喜您，数据已全部导入成功！共 " + successNum + " 条。", successNum));
        }
        return resultMsg.toString();
    }


    /**
     * Create project-user and role list from frontend
     *
     * @param attProject Project info with user and role ID lists
     */
    @Override
    public Boolean createUserListAndRoleList(AttProjectUserRelSaveReqVO attProject) {
        List<AttProjectUserRelDO> attProjectUserRelDOList = new ArrayList<>();
        List<SysUserRole> sysUserRoleList = new ArrayList<>();
        for (Long userId : attProject.getUserIdList()) {
            SysUser user = sysUserMapper.selectUserById(userId);
            if (user == null || !"0".equals(user.getStatus())) {
                throw new ServiceException("att.error.project.user.disabled", "该系统用户已停用，不能添加为项目成员。");
            }
            AttProjectUserRelDO attProjectUserRelDO = new AttProjectUserRelDO();
            attProjectUserRelDO.setUserId(userId);
            attProjectUserRelDO.setProjectId(attProject.getProjectId());
            attProjectUserRelDOList.add(attProjectUserRelDO);
            for (Long roleId : attProject.getRoleIdList()) {
                SysUserRole sysUserRole = new SysUserRole();
                sysUserRole.setRoleId(roleId);
                sysUserRole.setUserId(userId);
                sysUserRoleList.add(sysUserRole);
            }
        }
        Boolean aBoolean = attProjectUserRelMapper.insertBatch(attProjectUserRelDOList);
        int i = sysUserRoleMapper.batchUserRole(sysUserRoleList);
        return aBoolean && i != -1;
    }

    /**
     * Get project-user relationship details including role info
     *
     * @param id
     * @return
     */
    @Override
    public AttProjectUserRelRespVO getRoleUser(Long id) {
        AttProjectUserRelDO attProjectUserRelDO = attProjectUserRelMapper.selectById(id);
        SysUser sysUser = sysUserMapper.selectUserById(attProjectUserRelDO.getUserId());
        attProjectUserRelDO.setUserName(sysUser.getUserName());
        attProjectUserRelDO.setNickName(sysUser.getNickName());
        attProjectUserRelDO.setPhoneNumber(sysUser.getPhonenumber());
        List<SysUserRole> userRoleList = sysUserRoleMapper.getUserRoleByRoleId(attProjectUserRelDO.getUserId());
        List<Long> roleIdList = userRoleList.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        SysRole sysRole = new SysRole();
        sysRole.setProjectId(attProjectUserRelDO.getProjectId());
        List<SysRole> sysRoleList = sysRoleMapper.selectRoleList(sysRole);
        Set<Long> roleSet = new HashSet<>();
        for (SysRole role : sysRoleList) {
            if (roleIdList.contains(role.getRoleId())) {
                roleSet.add(role.getRoleId());
            }
        }
        AttProjectUserRelRespVO attProjectUserRelRespVO = BeanUtils.toBean(attProjectUserRelDO, AttProjectUserRelRespVO.class);
        attProjectUserRelRespVO.setRoleIdList(roleSet.stream().collect(Collectors.toList()));
        return attProjectUserRelRespVO;
    }
}
