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
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordSaveReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordPageReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelMaintainRecordDO;

/**
 * 实体模型-维护记录Service接口
 *
 * @author FXB
 * @date 2026-05-22
 */
public interface IMdmModelMaintainRecordService extends IService<MdmModelMaintainRecordDO> {

    /**
     * 获得实体模型-维护记录分页列表
     *
     * @param pageReqVO 分页请求
     * @return 实体模型-维护记录分页列表
     */
    PageResult<MdmModelMaintainRecordDO> getMdmModelMaintainRecordPage(MdmModelMaintainRecordPageReqVO pageReqVO);

    /**
     * 创建实体模型-维护记录
     *
     * @param createReqVO 实体模型-维护记录信息
     * @return 实体模型-维护记录编号
     */
    Long createMdmModelMaintainRecord(MdmModelMaintainRecordSaveReqVO createReqVO);

    /**
     * 更新实体模型-维护记录
     *
     * @param updateReqVO 实体模型-维护记录信息
     */
    int updateMdmModelMaintainRecord(MdmModelMaintainRecordSaveReqVO updateReqVO);

    /**
     * 删除实体模型-维护记录
     *
     * @param idList 实体模型-维护记录编号
     */
    int removeMdmModelMaintainRecord(Collection<Long> idList);

    /**
     * 获得实体模型-维护记录详情
     *
     * @param id 实体模型-维护记录编号
     * @return 实体模型-维护记录
     */
    MdmModelMaintainRecordDO getMdmModelMaintainRecordById(Long id);

    /**
     * 获得全部实体模型-维护记录列表
     *
     * @return 实体模型-维护记录列表
     */
    List<MdmModelMaintainRecordDO> getMdmModelMaintainRecordList();

    /**
     * 获得全部实体模型-维护记录 Map
     *
     * @return 实体模型-维护记录 Map
     */
    Map<Long, MdmModelMaintainRecordDO> getMdmModelMaintainRecordMap();


    /**
     * 导入实体模型-维护记录数据
     *
     * @param importExcelList 实体模型-维护记录数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importMdmModelMaintainRecord(List<MdmModelMaintainRecordRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
