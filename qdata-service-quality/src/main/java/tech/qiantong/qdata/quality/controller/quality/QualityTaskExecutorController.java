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

package tech.qiantong.qdata.quality.controller.quality;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataAccessException;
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
@Slf4j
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
        Integer pageNum = checkErrorDataReqDTO.getPageNum();
        Integer pageSize = checkErrorDataReqDTO.getPageSize();
        if (pageNum == null || pageSize == null || pageNum < 1 || pageSize < 1) {
            return AjaxResult.error("问题明细分页参数无效");
        }
        try {
            return AjaxResult.success(qualityTaskExecutorService.pageErrorData(
                    PageRequest.of(pageNum - 1, pageSize), checkErrorDataReqDTO));
        } catch (DataAccessException e) {
            log.error("读取质量问题明细失败，reportId={}", checkErrorDataReqDTO.getReportId(), e);
            return AjaxResult.error("读取问题明细失败，请检查质量服务数据库和明细表");
        }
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
