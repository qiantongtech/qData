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

package tech.qiantong.qdata.module.dpp.controller.admin.etl;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.componetVerify.ComponetVerifyReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.componetVerify.ComponetVerifyResult;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlComponetVerifyService;
import tech.qiantong.qdata.module.dpp.utils.model.ComponentVerifyErrorData;

import javax.annotation.Resource;

/**
 * <P>
 * 用途:组件校验控制器
 * 接口路径规范: /组件名称驼峰/校验内容
 * 如果是功能的就是 /common/校验内容
 * </p>
 *
 * @author: FXB
 * @create: 2026-07-08 15:17
 **/
@Tag(name = "组件校验API")
@RestController
@RequestMapping("/dpp/etlComponetVerify")
public class DppEtlComponetVerifyController extends BaseController {

    @Resource
    private IDppEtlComponetVerifyService dppEtlComponetVerifyService;


    @Operation(summary = "组件")
    @PostMapping("/componet")
    public CommonResult<ComponetVerifyResult<ComponentVerifyErrorData>> verify(@RequestBody ComponetVerifyReqVO req) {
        return CommonResult.success(dppEtlComponetVerifyService.verify(req));
    }
}
