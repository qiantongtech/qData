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

package tech.qiantong.qdata.module.mdm.service.model.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.YouBianCodeUtil;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelCatPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelCatRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelCatSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelCatDO;
import tech.qiantong.qdata.module.mdm.dal.mapper.model.MdmModelCatMapper;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelCatService;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelService;
import tech.qiantong.qdata.mybatis.core.query.LambdaQueryWrapperX;

/**
 * 实体模型类目管理Service业务层处理
 *
 * @author FXB
 * @date 2026-05-22
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MdmModelCatServiceImpl extends ServiceImpl<MdmModelCatMapper, MdmModelCatDO> implements IMdmModelCatService {
    @Resource
    private MdmModelCatMapper mdmModelCatMapper;

    @Resource
    private IMdmModelService mdmModelService;

    @Override
    public PageResult<MdmModelCatDO> getMdmModelCatPage(MdmModelCatPageReqVO pageReqVO) {
        return mdmModelCatMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMdmModelCat(MdmModelCatSaveReqVO createReqVO) {
        MdmModelCatDO dictType = BeanUtils.toBean(createReqVO, MdmModelCatDO.class);
        dictType.setCode(createCode(createReqVO.getParentId(), null));
        mdmModelCatMapper.insert(dictType);
        return dictType.getId();
    }
    public String createCode(Long parentId, String parentCode) {
        String categoryCode = null;
        /*
         * 分成三种情况
         * 1.数据库无数据 调用YouBianCodeUtil.getNextYouBianCode(null);
         * 2.添加子节点，无兄弟元素 YouBianCodeUtil.getSubYouBianCode(parentCode,null);
         * 3.添加子节点有兄弟元素 YouBianCodeUtil.getNextYouBianCode(lastCode);
         * */
        //找同类 确定上一个最大的code值
        LambdaQueryWrapper<MdmModelCatDO> query = new LambdaQueryWrapper<MdmModelCatDO>()
                .eq(MdmModelCatDO::getParentId, parentId)
                .likeRight(StringUtils.isNotBlank(parentCode), MdmModelCatDO::getCode, parentCode)
                .isNotNull(MdmModelCatDO::getCode)
                .orderByDesc(MdmModelCatDO::getCode);
        List<MdmModelCatDO> list = mdmModelCatMapper.selectList(query);
        if (list == null || list.size() == 0) {
            if (parentId == 0) {
                //情况1
                categoryCode = YouBianCodeUtil.getNextYouBianCode(null);
            } else {
                //情况2
                MdmModelCatDO parent = mdmModelCatMapper.selectById(parentId);
                categoryCode = YouBianCodeUtil.getSubYouBianCode(parent.getCode(), null);
            }
        } else {
            //情况3
            categoryCode = YouBianCodeUtil.getNextYouBianCode(list.get(0).getCode());
        }
        return categoryCode;
    }


    @Override
    public int updateMdmModelCat(MdmModelCatSaveReqVO updateReqVO) {
        // 相关校验
        MdmModelCatDO catDO = mdmModelCatMapper.selectById(updateReqVO.getId());
        if (catDO == null) {
            return 0;
        }
        //判断是否选择了他自己
        if (catDO.getId().equals(updateReqVO.getParentId())){
            throw new ServiceException("切换上级不能选择自身作为上级类目");
        }
        if (Boolean.FALSE.equals(updateReqVO.getValidFlag())) {
            Long countData = mdmModelService.getCountByCatCode(catDO.getCode());
            if (countData > 0) {
                throw new ServiceException("存在实体模型，不允许禁用");
            }
            mdmModelCatMapper.updateValidFlag(catDO.getCode(), updateReqVO.getValidFlag());
        } else if (Boolean.TRUE.equals(updateReqVO.getValidFlag())) {
            MdmModelCatDO parent = mdmModelCatMapper.selectById(catDO.getParentId());
            if (parent != null && Boolean.FALSE.equals(parent.getValidFlag())) {
                throw new ServiceException("须先启用父级");
            }
        }

        // 更新实体模型类目管理
        MdmModelCatDO updateObj = BeanUtils.toBean(updateReqVO, MdmModelCatDO.class);
        return mdmModelCatMapper.updateById(updateObj);
    }

    @Override
    public int removeMdmModelCat(Long id) {
        int count = 0;
        MdmModelCatDO cat = mdmModelCatMapper.selectById(id);
        //判断是否存在数据
        if (mdmModelService.getCountByCatCode(cat.getCode()) > 0) {
            throw new ServiceException("存在实体模型，不允许删除");
        }
        if (cat != null) {
            count += mdmModelCatMapper.delete(Wrappers.lambdaQuery(MdmModelCatDO.class)
                    .likeRight(MdmModelCatDO::getCode, cat.getCode()));
        }
        return count;
    }

    @Override
    public MdmModelCatDO getMdmModelCatById(Long id) {
        return mdmModelCatMapper.selectById(id);
    }

    @Override
    public List<MdmModelCatDO> getMdmModelCatList() {
        return mdmModelCatMapper.selectList();
    }

    @Override
    public Map<Long, MdmModelCatDO> getMdmModelCatMap() {
        List<MdmModelCatDO> mdmModelCatList = mdmModelCatMapper.selectList();
        return mdmModelCatList.stream()
                .collect(Collectors.toMap(
                        MdmModelCatDO::getId,
                        mdmModelCatDO -> mdmModelCatDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 导入实体模型类目管理数据
     *
     * @param importExcelList 实体模型类目管理数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importMdmModelCat(List<MdmModelCatRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (MdmModelCatRespVO respVO : importExcelList) {
            try {
                MdmModelCatDO mdmModelCatDO = BeanUtils.toBean(respVO, MdmModelCatDO.class);
                Long mdmModelCatId = respVO.getId();
                if (isUpdateSupport) {
                    if (mdmModelCatId != null) {
                        MdmModelCatDO existingMdmModelCat = mdmModelCatMapper.selectById(mdmModelCatId);
                        if (existingMdmModelCat != null) {
                            mdmModelCatMapper.updateById(mdmModelCatDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + mdmModelCatId + " 的实体模型类目管理记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + mdmModelCatId + " 的实体模型类目管理记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<MdmModelCatDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", mdmModelCatId);
                    MdmModelCatDO existingMdmModelCat = mdmModelCatMapper.selectOne(queryWrapper);
                    if (existingMdmModelCat == null) {
                        mdmModelCatMapper.insert(mdmModelCatDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + mdmModelCatId + " 的实体模型类目管理记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + mdmModelCatId + " 的实体模型类目管理记录已存在。");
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
    public List<MdmModelCatDO> getMdmModelCatList(MdmModelCatPageReqVO mdmModelCat) {
        LambdaQueryWrapperX<MdmModelCatDO> queryWrapperX = new LambdaQueryWrapperX<>();
        queryWrapperX.likeIfPresent(MdmModelCatDO::getName, mdmModelCat.getName())
                .likeRightIfPresent(MdmModelCatDO::getCode, mdmModelCat.getCode())
                .eqIfPresent(MdmModelCatDO::getValidFlag, mdmModelCat.getValidFlag())
                .orderByAsc(MdmModelCatDO::getSortOrder);
        return mdmModelCatMapper.selectList(queryWrapperX);
    }
}
