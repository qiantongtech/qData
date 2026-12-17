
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

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.exception.enums.GlobalErrorCodeConstants;
import tech.qiantong.qdata.module.dpp.utils.WebServeUtils;
import tech.qiantong.qdata.module.dpp.utils.webserver.WsdlResult;

/**
 *
 * @author: wang
 * @create: 2026-03-27 14:39
 **/
@Tag(name = "WebServe接口")
@RestController
@RequestMapping("/dpp/etlWebServer")
public class DppEtlWebServerController {


    /**
     * 根据wsdl接口获取数据
     */
    @GetMapping("/getDataByWsdl")
    public CommonResult<WsdlResult> getDataByWsdl(String wsdlUrl) {
        try {
            WsdlResult wsdlResult = WebServeUtils.parseWsdl(wsdlUrl);
            return CommonResult.success(wsdlResult);
        } catch (Exception e) {
            return CommonResult.error(GlobalErrorCodeConstants.ERROR.getCode(), "WSDL 解析失败，请检查地址或服务可用性。");
        }
    }
}
