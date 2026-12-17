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

package tech.qiantong.qdata.module.mdm.service.push.impl;

import java.util.*;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushColumnMappingDO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushDO;
import tech.qiantong.qdata.module.mdm.dal.mapper.push.MdmPushColumnMappingMapper;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushColumnMappingService;
import tech.qiantong.qdata.mybatis.config.MasterDataSourceConfig;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

/**
 * 主数据推送字段映射明细Service业务层处理
 *
 * @author FXB
 * @date 2026-05-22
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MdmPushColumnMappingServiceImpl extends ServiceImpl<MdmPushColumnMappingMapper, MdmPushColumnMappingDO> implements IMdmPushColumnMappingService {
    @Resource
    private MdmPushColumnMappingMapper mdmPushColumnMappingMapper;

    @Override
    public PageResult<MdmPushColumnMappingDO> getMdmPushColumnMappingPage(MdmPushColumnMappingPageReqVO pageReqVO) {
        return mdmPushColumnMappingMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMdmPushColumnMapping(MdmPushColumnMappingSaveReqVO createReqVO) {
        MdmPushColumnMappingDO dictType = BeanUtils.toBean(createReqVO, MdmPushColumnMappingDO.class);
        mdmPushColumnMappingMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateMdmPushColumnMapping(MdmPushColumnMappingSaveReqVO updateReqVO) {
        // 相关校验

        // 更新主数据推送字段映射明细
        MdmPushColumnMappingDO updateObj = BeanUtils.toBean(updateReqVO, MdmPushColumnMappingDO.class);
        return mdmPushColumnMappingMapper.updateById(updateObj);
    }

    @Override
    public int removeMdmPushColumnMapping(Collection<Long> idList) {
        // 批量删除主数据推送字段映射明细
        return mdmPushColumnMappingMapper.deleteBatchIds(idList);
    }

    @Override
    public MdmPushColumnMappingDO getMdmPushColumnMappingById(Long id) {
        return mdmPushColumnMappingMapper.selectById(id);
    }

    @Override
    public List<MdmPushColumnMappingDO> getMdmPushColumnMappingList() {
        return mdmPushColumnMappingMapper.selectList();
    }

    @Override
    public Map<Long, MdmPushColumnMappingDO> getMdmPushColumnMappingMap() {
        List<MdmPushColumnMappingDO> mdmPushColumnMappingList = mdmPushColumnMappingMapper.selectList();
        return mdmPushColumnMappingList.stream()
                .collect(Collectors.toMap(
                        MdmPushColumnMappingDO::getId,
                        mdmPushColumnMappingDO -> mdmPushColumnMappingDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 导入主数据推送字段映射明细数据
     *
     * @param importExcelList 主数据推送字段映射明细数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importMdmPushColumnMapping(List<MdmPushColumnMappingRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (MdmPushColumnMappingRespVO respVO : importExcelList) {
            try {
                MdmPushColumnMappingDO mdmPushColumnMappingDO = BeanUtils.toBean(respVO, MdmPushColumnMappingDO.class);
                Long mdmPushColumnMappingId = respVO.getId();
                if (isUpdateSupport) {
                    if (mdmPushColumnMappingId != null) {
                        MdmPushColumnMappingDO existingMdmPushColumnMapping = mdmPushColumnMappingMapper.selectById(mdmPushColumnMappingId);
                        if (existingMdmPushColumnMapping != null) {
                            mdmPushColumnMappingMapper.updateById(mdmPushColumnMappingDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + mdmPushColumnMappingId + " 的主数据推送字段映射明细记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + mdmPushColumnMappingId + " 的主数据推送字段映射明细记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<MdmPushColumnMappingDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", mdmPushColumnMappingId);
                    MdmPushColumnMappingDO existingMdmPushColumnMapping = mdmPushColumnMappingMapper.selectOne(queryWrapper);
                    if (existingMdmPushColumnMapping == null) {
                        mdmPushColumnMappingMapper.insert(mdmPushColumnMappingDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + mdmPushColumnMappingId + " 的主数据推送字段映射明细记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + mdmPushColumnMappingId + " 的主数据推送字段映射明细记录已存在。");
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
    public void removeByPushId(Long pushId) {
        this.remove(Wrappers.lambdaUpdate(MdmPushColumnMappingDO.class)
                .eq(MdmPushColumnMappingDO::getPushId, pushId));
    }

    @Override
    public List<MdmPushColumnMappingDO> listByPushId(Long pushId) {

        MPJLambdaWrapperX<MdmPushColumnMappingDO> lambdaWrapper = new MPJLambdaWrapperX<>();

        //拼接查询标签列表
        String subSelectSql = "SELECT\n" +
                "'['|| WM_CONCAT(DISTINCT '{\"key\":\"' || m.ORIGINAL_VALUE || '\",\"value\":\"' || m.CODE_NAME || '\"}' ) ||']'\n" +
                "FROM \n" +
                "     DP_CODE_MAP m \n" +
                "WHERE \n" +
                "    m.DEL_FLAG ='0' \n" +
                "    AND m.DATA_ELEM_ID = c.DATA_ELEM_ID \n" +
                "HAVING COUNT(m.ID) > 0";

        if (org.apache.commons.lang3.StringUtils.equals("mysql", MasterDataSourceConfig.getDatabaseType())) {
            subSelectSql = "SELECT \n" +
                    "    CONCAT(\n" +
                    "        '[', \n" +
                    "        GROUP_CONCAT(\n" +
                    "            DISTINCT CONCAT(\n" +
                    "                '{\"key\":\"', m.ORIGINAL_VALUE, \n" +
                    "                '\",\"value\":\"', m.CODE_NAME, \n" +
                    "                '\"}'\n" +
                    "            )\n" +
                    "        ), \n" +
                    "        ']'\n" +
                    "    ) AS json_result\n" +
                    "FROM \n" +
                    "     DP_CODE_MAP m \n" +
                    "WHERE \n" +
                    "    m.DEL_FLAG ='0' \n" +
                    "    AND m.DATA_ELEM_ID = c.DATA_ELEM_ID \n" +
                    "HAVING COUNT(m.ORIGINAL_VALUE) > 0";
        } else if (org.apache.commons.lang3.StringUtils.equalsAny(
                MasterDataSourceConfig.getDatabaseType(), "kingbase8", "highgo")) {
            subSelectSql = "SELECT \n" +
                    "    CONCAT_WS('','[' , STRING_AGG(DISTINCT CONCAT_WS('', '{\"key\":\"', m.ORIGINAL_VALUE, '\",\"value\":\"', m.CODE_NAME, '\"}'), ',') , ']')\n" +
                    "FROM \n" +
                    "     DP_CODE_MAP m \n" +
                    "WHERE \n" +
                    "    m.DEL_FLAG ='0' \n" +
                    "    AND m.DATA_ELEM_ID = c.DATA_ELEM_ID \n" +
                    "HAVING COUNT(m.ORIGINAL_VALUE) > 0";
        }
        lambdaWrapper.select("(" + subSelectSql + ") AS dicts");

        lambdaWrapper.selectAll(MdmPushColumnMappingDO.class)
                .innerJoin(MdmModelColumnDO.class, "c", MdmModelColumnDO::getId, MdmPushColumnMappingDO::getColumnId);
        lambdaWrapper.eq(MdmPushColumnMappingDO::getPushId, pushId).orderByAsc(MdmPushColumnMappingDO::getSortOrder);

        return this.list(lambdaWrapper);
    }
}
