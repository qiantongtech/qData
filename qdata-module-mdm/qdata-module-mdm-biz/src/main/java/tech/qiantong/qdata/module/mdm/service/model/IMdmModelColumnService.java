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

import java.util.List;
import java.util.Map;
import java.util.Collection;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnSaveReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnPageReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnDO;

/**
 * 实体模型-字段Service接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface IMdmModelColumnService extends IService<MdmModelColumnDO> {

    /**
     * 获得实体模型-字段分页列表
     *
     * @param pageReqVO 分页请求
     * @return 实体模型-字段分页列表
     */
    PageResult<MdmModelColumnDO> getMdmModelColumnPage(MdmModelColumnPageReqVO pageReqVO);

    /**
     * 创建实体模型-字段
     *
     * @param createReqVO 实体模型-字段信息
     * @return 实体模型-字段编号
     */
    Long createMdmModelColumn(MdmModelColumnSaveReqVO createReqVO);

    /**
     * 更新实体模型-字段
     *
     * @param updateReqVO 实体模型-字段信息
     */
    int updateMdmModelColumn(MdmModelColumnSaveReqVO updateReqVO);

    void validateColumnConfiguration(MdmModelColumnDO column);

    /**
     * 删除实体模型-字段
     *
     * @param idList 实体模型-字段编号
     */
    int removeMdmModelColumn(Collection<Long> idList);

    /**
     * 获得实体模型-字段详情
     *
     * @param id 实体模型-字段编号
     * @return 实体模型-字段
     */
    MdmModelColumnDO getMdmModelColumnById(Long id);

    /**
     * 获得全部实体模型-字段列表
     *
     * @return 实体模型-字段列表
     */
    List<MdmModelColumnDO> getMdmModelColumnList();

    /**
     * 获得全部实体模型-字段 Map
     *
     * @return 实体模型-字段 Map
     */
    Map<Long, MdmModelColumnDO> getMdmModelColumnMap();


    /**
     * 导入实体模型-字段数据
     *
     * @param importExcelList 实体模型-字段数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importMdmModelColumn(List<MdmModelColumnRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 根据模型编号查询字段列表
     *
     * @param modelId 模型编号
     * @return 字段列表
     */
    List<MdmModelColumnDO> listByModelId(Long modelId);

    List<MdmModelColumnDO> listByModelIdAndPresetFlag(Long modelId, String presetFlag);

    PageResult<MdmModelColumnDO> listColumnAndDataElem(MdmModelColumnPageReqVO mdmModelColumn);

    Integer removeDataElem(List<Long> list);

    MdmModelColumnDO getColumnAndDataElemById(Long id);
}
