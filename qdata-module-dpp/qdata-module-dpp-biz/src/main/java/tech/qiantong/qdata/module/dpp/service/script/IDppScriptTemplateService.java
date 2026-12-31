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
package tech.qiantong.qdata.module.dpp.service.script;

import java.util.Map;
import tech.qiantong.qdata.module.dpp.controller.admin.script.vo.*;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dpp.dal.dataobject.script.DppScriptTemplateDO;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

public interface IDppScriptTemplateService extends IService<DppScriptTemplateDO> {

    /** 分页查询 */
    PageResult<DppScriptTemplateRespVO> list(DppScriptTemplatePageReqVO query);

    /** 详情 */
    DppScriptTemplateRespVO detail(String projectCode, Long id);

    /** 新增脚本模板，默认禁用 */
    Long create(DppScriptTemplateSaveReqVO request);

    /** 修改 */
    Integer updateTemplate(DppScriptTemplateSaveReqVO request);

    /** 批量启用 */
    Boolean enable(String projectCode, List<Long> ids);

    /** 批量禁用 */
    Boolean disable(String projectCode, List<Long> ids);

    /** 批量删除 */
    Integer removeTemplates(String projectCode, List<Long> ids);

    String runOnce(DppScriptTemplateRunReqVO request, Long userId);

    Map<String, Object> runStatus(String projectCode, Long userId, String runId);

    String runLog(String projectCode, Long userId, String runId);

    void stopRun(String projectCode, Long userId, String runId);
}
