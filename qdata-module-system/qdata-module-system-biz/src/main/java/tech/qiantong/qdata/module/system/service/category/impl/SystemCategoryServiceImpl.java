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

package tech.qiantong.qdata.module.system.service.category.impl;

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
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.system.controller.admin.category.vo.SystemCategoryPageReqVO;
import tech.qiantong.qdata.module.system.controller.admin.category.vo.SystemCategoryRespVO;
import tech.qiantong.qdata.module.system.controller.admin.category.vo.SystemCategorySaveReqVO;
import tech.qiantong.qdata.module.system.dal.dataobject.category.SystemCategoryDO;
import tech.qiantong.qdata.module.system.dal.mapper.category.SystemCategoryMapper;
import tech.qiantong.qdata.module.system.service.category.ISystemCategoryService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统分类Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class SystemCategoryServiceImpl extends ServiceImpl<SystemCategoryMapper, SystemCategoryDO> implements ISystemCategoryService {
    @Resource
    private SystemCategoryMapper systemCategoryMapper;

    @Override
    public PageResult<SystemCategoryDO> getSystemCategoryPage(SystemCategoryPageReqVO pageReqVO) {
        return systemCategoryMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createSystemCategory(SystemCategorySaveReqVO createReqVO) {
        SystemCategoryDO dictType = BeanUtils.toBean(createReqVO, SystemCategoryDO.class);
        systemCategoryMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateSystemCategory(SystemCategorySaveReqVO updateReqVO) {
        // 相关校验

        // 更新系统分类
        SystemCategoryDO updateObj = BeanUtils.toBean(updateReqVO, SystemCategoryDO.class);
        return systemCategoryMapper.updateById(updateObj);
    }

    @Override
    public int removeSystemCategory(Collection<Long> idList) {
        // 批量删除系统分类
        return systemCategoryMapper.deleteBatchIds(idList);
    }

    @Override
    public SystemCategoryDO getSystemCategoryById(Long id) {
        return systemCategoryMapper.selectById(id);
    }

    @Override
    public List<SystemCategoryDO> getSystemCategoryList() {
        return systemCategoryMapper.selectList();
    }

    @Override
    public Map<Long, SystemCategoryDO> getSystemCategoryMap() {
        List<SystemCategoryDO> systemCategoryList = systemCategoryMapper.selectList();
        return systemCategoryList.stream()
                .collect(Collectors.toMap(SystemCategoryDO::getId, systemCategoryDO -> systemCategoryDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing));
    }


    /**
     * 导入系统分类数据
     *
     * @param importExcelList 系统分类数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importSystemCategory(List<SystemCategoryRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (SystemCategoryRespVO respVO : importExcelList) {
            try {
                SystemCategoryDO systemCategoryDO = BeanUtils.toBean(respVO, SystemCategoryDO.class);
                Long systemCategoryId = respVO.getId();
                if (isUpdateSupport) {
                    if (systemCategoryId != null) {
                        SystemCategoryDO existingSystemCategory = systemCategoryMapper.selectById(systemCategoryId);
                        if (existingSystemCategory != null) {
                            systemCategoryMapper.updateById(systemCategoryDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + systemCategoryId + " 的系统分类记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + systemCategoryId + " 的系统分类记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<SystemCategoryDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", systemCategoryId);
                    SystemCategoryDO existingSystemCategory = systemCategoryMapper.selectOne(queryWrapper);
                    if (existingSystemCategory == null) {
                        systemCategoryMapper.insert(systemCategoryDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + systemCategoryId + " 的系统分类记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + systemCategoryId + " 的系统分类记录已存在。");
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
    public List<TreeData> treeByCode(String code) {
        // 查询指定编码前缀下已发布的分类，按分类排序升序返回，保证同一层级节点的先后顺序与配置一致
        List<SystemCategoryDO> list = this.list(Wrappers.lambdaQuery(SystemCategoryDO.class)
                .eq(SystemCategoryDO::getStatus, "1")
                .likeRight(SystemCategoryDO::getCode, code)
                .ne(SystemCategoryDO::getCode,code)
                .orderByAsc(SystemCategoryDO::getSortOrder));

        // 将分类转换为树节点，同时记录每个节点的排序值，供根节点排序使用
        List<TreeData> treeDataList = new ArrayList<>(list.size());
        Map<Long, Long> sortOrderMap = new HashMap<>(list.size());
        for (SystemCategoryDO systemCategoryDO : list) {
            treeDataList.add(TreeData.builder()
                    .id(systemCategoryDO.getId())
                    .parentId(systemCategoryDO.getParentId())
                    .name(systemCategoryDO.getName())
                    .otherData(JSONObject.of(
                            "code", systemCategoryDO.getCode(), "parentCode", systemCategoryDO.getCode()
                                    .substring(0, systemCategoryDO.getCode().length() - 3)
                    ))
                    .build());
            sortOrderMap.put(systemCategoryDO.getId(), systemCategoryDO.getSortOrder());
        }

        // 以节点 id 为键建立索引，便于根据 parentId 快速定位父节点
        Map<Long, TreeData> treeDataMap = treeDataList.stream()
                .collect(Collectors.toMap(TreeData::getId, treeData -> treeData, (existing, replacement) -> existing));

        // 遍历所有节点，将自己挂到父节点的 children 下；找不到父节点说明自身已是根节点，跳过即可
        for (TreeData treeData : treeDataList) {
            TreeData parent = treeDataMap.get(treeData.getParentId());
            if (parent == null) {
                continue;
            }
            List<TreeData> children = parent.getChildren();
            if (children == null) {
                children = new ArrayList<>();
                parent.setChildren(children);
            }
            children.add(treeData);
        }

        // 只保留 parentId 为 0 的根节点，并按分类排序升序返回
        return treeDataList.stream()
                .filter(treeData -> Objects.equals(treeData.getOtherData().getString("parentCode"), code))
                .sorted(Comparator.comparing(treeData -> sortOrderMap.getOrDefault(treeData.getId(), 0L)))
                .collect(Collectors.toList());
    }
}
