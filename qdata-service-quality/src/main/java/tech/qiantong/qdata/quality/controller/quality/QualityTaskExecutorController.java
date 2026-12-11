/*
 * Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * This file is part of qData Data Middle Platform (Open Source Edition).
 *
 * qData is licensed under Apache License 2.0 with additional qData terms.
 * You may use qData for commercial purposes, but you may not remove, hide,
 * modify, or replace the qData logo, copyright notices, license notices,
 * or attribution information without a separate commercial license.
 *
 * White-label use, OEM distribution, rebranding, or presenting qData as
 * another product requires separate commercial authorization from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * Business License: https://docs.qdata.tech/business/policy.html
 * See the LICENSE file in the project root for full license information.
 */

package tech.qiantong.qdata.quality.controller.quality;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.quality.controller.quality.vo.CheckErrorDataReqDTO;
import tech.qiantong.qdata.quality.controller.quality.vo.QualityRuleQueryReqDTO;
import tech.qiantong.qdata.quality.service.quality.QualityTaskExecutorService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * Data Service Category Management Controller
 *
 * @author qdata
 * @date 2025-03-11
 */
@Tag(name = "数据服务类目管理")
@RestController
@RequestMapping("/quality/qualityTaskExecutor")
@Validated
public class QualityTaskExecutorController extends BaseController {
    @Resource
    private QualityTaskExecutorService qualityTaskExecutorService;


    /**
     * Error data paging query
     *
     * @param pageNum
     * @param pageSize
     * @param ruleId rule id
     * @param reportId
     * @return
     */
    @PostMapping("/pageErrorData")
    public AjaxResult pageErrorData(@RequestBody CheckErrorDataReqDTO checkErrorDataReqDTO) {
        if (StringUtils.isBlank(checkErrorDataReqDTO.getReportId())) {
            return AjaxResult.error(MessageUtils.messageWithFallback(
                    "sys.error.param.empty", "Parameter cannot be empty"));
        }
        return AjaxResult.success(qualityTaskExecutorService.pageErrorData(PageRequest.of(checkErrorDataReqDTO.getPageNum() - 1, checkErrorDataReqDTO.getPageSize()), checkErrorDataReqDTO));
    }

    /**
     * Modify erroneous data
     */
    @PostMapping("/updateErrorData")
    public AjaxResult updateErrorData(@RequestBody CheckErrorDataReqDTO dto) {
        boolean success = qualityTaskExecutorService.updateErrorData(dto);
        return AjaxResult.success(success); // data: true / false
    }


    /** Returns a localized business error for the DPP client. */
    @ExceptionHandler(ServiceException.class)
    public AjaxResult handleServiceException(ServiceException exception) {
        Integer code = exception.getCode();
        return code == null ? AjaxResult.error(exception.getMessage())
                : AjaxResult.error(code, exception.getMessage());
    }

    /**
     * Correct data paging query
     *
     * @return
     */
    @PostMapping("/generateValidationValidDataSql")
    public AjaxResult generateValidationValidDataSql(@RequestBody QualityRuleQueryReqDTO queryReqDTO) {
        return AjaxResult.success(qualityTaskExecutorService.generateValidationValidDataSql(queryReqDTO));
    }

    /**
     * Wrong data
     *
     * @return
     */
    @PostMapping("/generateValidationErrorDataSql")
    public AjaxResult generateValidationErrorDataSql(@RequestBody   QualityRuleQueryReqDTO queryReqDTO) {
        return AjaxResult.success(qualityTaskExecutorService.generateValidationErrorDataSql(queryReqDTO));
    }


    /**
     *
     * @param id
     * @return
     */
    @Log(title = "log.op.title.quality.task.job", businessType = BusinessType.UPDATE)
    @PutMapping("/runExecuteTask/{id}")
    public AjaxResult runExecuteTask(@PathVariable("id") String id) {
        qualityTaskExecutorService.executeTask(id);
        return success() ;
    }



    /**
     * User input data verification
     *
     * @return
     */
    @PostMapping("/generateDataCheck")
    public AjaxResult generateDataCheck(@RequestBody QualityRuleQueryReqDTO queryReqDTO) {
        Object string = qualityTaskExecutorService.generateDataCheck(queryReqDTO);
        return AjaxResult.success(string);
    }


}
