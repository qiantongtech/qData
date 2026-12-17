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

package tech.qiantong.qdata.module.dm.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.api.entity.dto.DmEntityLogReqDTO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityLogSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityLogDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 业务实体-日志Service接口
 *
 * @author liuhaoyu
 * @date 2026-10-12
 */
public interface IDmEntityLogService extends IService<DmEntityLogDO> {

    /**
     * 保存实体主表及三张关系表在指定版本下的完整快照。
     * 参数仅使用实体ID、版本号、变更类型、变更说明及操作信息；
     * 快照业务字段从数据库读取，日志主键由持久层生成。
     */
    Long saveVersionSnapshot(DmEntityLogReqDTO reqDTO);

    /** 查询实体历史日志中的最大版本号。 */
    Long getLatestVersion(Long entityId);

    /**
     * 获得业务实体-日志分页列表
     *
     * @param pageReqVO 分页请求
     * @return 业务实体-日志分页列表
     */
    PageResult<DmEntityLogDO> getDmEntityLogPage(DmEntityLogPageReqVO pageReqVO);

    /**
     * 创建业务实体-日志
     *
     * @param createReqVO 业务实体-日志信息
     * @return 业务实体-日志编号
     */
    Long createDmEntityLog(DmEntityLogSaveReqVO createReqVO);

    /**
     * 更新业务实体-日志
     *
     * @param updateReqVO 业务实体-日志信息
     */
    int updateDmEntityLog(DmEntityLogSaveReqVO updateReqVO);

    /**
     * 删除业务实体-日志
     *
     * @param idList 业务实体-日志编号
     */
    int removeDmEntityLog(Collection<Long> idList);

    /** 查询实体的全部版本日志。 */
    List<DmEntityLogDO> getDmEntityLogsByEntityId(Long entityId);

    /**
     * 获得全部业务实体-日志列表
     *
     * @return 业务实体-日志列表
     */
    List<DmEntityLogDO> getDmEntityLogList();

    /**
     * 获得全部业务实体-日志 Map
     *
     * @return 业务实体-日志 Map
     */
    Map<Long, DmEntityLogDO> getDmEntityLogMap();


    /**
     * 导入业务实体-日志数据
     *
     * @param importExcelList 业务实体-日志数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importDmEntityLog(List<DmEntityLogRespVO> importExcelList, boolean isUpdateSupport, String operName);

}
