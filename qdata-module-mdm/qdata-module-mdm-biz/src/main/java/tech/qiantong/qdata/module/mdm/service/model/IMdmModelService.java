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

package tech.qiantong.qdata.module.mdm.service.model;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMethodReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 实体模型Service接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface IMdmModelService extends IService<MdmModelDO> {

    /**
     * 获得实体模型分页列表
     *
     * @param pageReqVO 分页请求
     * @return 实体模型分页列表
     */
    PageResult<MdmModelDO> getMdmModelPage(MdmModelPageReqVO pageReqVO);

    /**
     * 创建实体模型
     *
     * @param createReqVO 实体模型信息
     * @return 实体模型编号
     */
    Long createMdmModel(MdmModelSaveReqVO createReqVO);

    Long getCountByCatCode(String code);

    /**
     * 更新实体模型
     *
     * @param updateReqVO 实体模型信息
     */
    int updateMdmModel(MdmModelSaveReqVO updateReqVO);

    /**
     * 删除实体模型
     *
     * @param idList 实体模型编号
     */
    int removeMdmModel(Collection<Long> idList);

    /**
     * 获得实体模型详情
     *
     * @param id 实体模型编号
     * @return 实体模型
     */
    MdmModelDO getMdmModelById(Long id);

    /**
     * 获得全部实体模型列表
     *
     * @return 实体模型列表
     */
    List<MdmModelDO> getMdmModelList();

    /**
     * 获得全部实体模型 Map
     *
     * @return 实体模型 Map
     */
    Map<Long, MdmModelDO> getMdmModelMap();


    /**
     * 导入实体模型数据
     *
     * @param importExcelList 实体模型数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importMdmModel(List<MdmModelRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 根据模型ID查询数据列表（分页）
     * TODO
     * @param modelId   模型ID
     * @param pageNum   页码
     * @param pageSize  每页条数
     * @param filter    过滤条件（可选）
     * @param orderBy   排序字段列表（可选）
     * @return 包含列信息、数据列表和总数的Map
     */
    Map<String, Object> getModelData(Long modelId, Integer pageNum, Integer pageSize, String filter, List<Map> orderBy);

    /**
     * 新增模型数据（带操作日志）
     *
     * @param modelId      模型ID
     * @param data         要新增的数据（字段名-值映射）
     * @param operatorId   操作人ID
     * @param operatorName 操作人姓名
     * @return 影响行数
     */
    int addModelData(Long modelId, Map<String, Object> data, Long operatorId, String operatorName);

    /**
     * 删除模型数据（带操作日志）
     *
     * @param modelId      模型ID
     * @param dataId       数据ID
     * @param operatorId   操作人ID
     * @param operatorName 操作人姓名
     * @return 影响行数
     */
    int deleteModelData(Long modelId, String dataId, Long operatorId, String operatorName);

    /**
     * 修改模型数据（带操作日志）
     *
     * @param modelId      模型ID
     * @param data         要修改的数据（字段名-值映射，必须包含主键id）
     * @param operatorId   操作人ID
     * @param operatorName 操作人姓名
     * @return 影响行数
     */
    int updateModelData(Long modelId, Map<String, Object> data, Long operatorId, String operatorName);

    // 创建实体模型物化表
    Long createMdmMaterializedTable(MdmModelMethodReqVO mdmModelMaterialized);


    /**
     * 停用/启用模型数据
     *
     * @param modelId      模型ID
     * @param dataId       数据ID
     * @param status       状态（0：启用，1：停用）
     * @param operatorId   操作人ID
     * @param operatorName 操作人姓名
     * @return 影响行数
     */
    int updateModelDataStatus(Long modelId, String dataId, String status, Long operatorId, String operatorName);

    /**
     * 生成自动编码预览（不入库，仅返回编码值）
     *
     * @param modelId 模型ID
     * @return 自动编码字段的编码值Map（key为字段英文名，value为生成的编码）
     */
    Map<String, Object> generateAutoCodes(Long modelId);
}
