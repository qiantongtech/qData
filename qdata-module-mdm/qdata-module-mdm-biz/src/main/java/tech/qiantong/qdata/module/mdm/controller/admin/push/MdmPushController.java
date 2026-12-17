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

package tech.qiantong.qdata.module.mdm.controller.admin.push;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;

import cn.hutool.core.date.DateUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.common.exception.enums.GlobalErrorCodeConstants;
import tech.qiantong.qdata.module.mdm.api.push.enums.MdmPushTriggerTypeEnum;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingSaveReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushSaveReqVO;
import tech.qiantong.qdata.module.mdm.convert.push.MdmPushConvert;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushDO;
import tech.qiantong.qdata.module.mdm.service.push.IMdmIncrementalPushService;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushColumnMappingService;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushService;

/**
 * 主数据推送Controller
 *
 * @author FXB
 * @date 2026-05-22
 */
@Slf4j
@Tag(name = "主数据推送")
@RestController
@RequestMapping("/mdm/push")
@Validated
public class MdmPushController extends BaseController {
    @Resource
    private IMdmPushService mdmPushService;

    @Resource
    private IMdmPushColumnMappingService mdmPushColumnMappingService;

    @Resource
    private IMdmIncrementalPushService mdmIncrementalPushService;

    @Operation(summary = "查询主数据推送列表")
    @PreAuthorize("@ss.hasPermi('mdm:push:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<MdmPushRespVO>> list(MdmPushPageReqVO mdmPush) {
        if (mdmPush.getStartTime() != null) {
            mdmPush.setStartTime(DateUtil.parse(DateUtil.formatDate(mdmPush.getStartTime()) + " 00:00:00"));
        }
        if (mdmPush.getEndTime() != null) {
            mdmPush.setEndTime(DateUtil.parse(DateUtil.formatDate(mdmPush.getEndTime()) + " 23:59:59"));
        }
        return CommonResult.success(mdmPushService.getMdmPushPage(mdmPush));
    }

    @Operation(summary = "获取主数据推送详细信息")
    @PreAuthorize("@ss.hasPermi('mdm:push:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<MdmPushRespVO> getInfo(@PathVariable("id") Long id) {
        MdmPushDO mdmPushDO = mdmPushService.getMdmPushById(id);
        MdmPushRespVO respVO = BeanUtils.toBean(mdmPushDO, MdmPushRespVO.class);
        if (respVO != null) {
            respVO.setColumnList(BeanUtils.toBean(mdmPushColumnMappingService.listByPushId(mdmPushDO.getId()), MdmPushColumnMappingSaveReqVO.class));
        }
        return CommonResult.success(respVO);
    }

    @Operation(summary = "新增主数据推送")
    @PreAuthorize("@ss.hasPermi('mdm:push:add')")
    @Log(title = "主数据推送", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody MdmPushSaveReqVO mdmPush) {
        mdmPush.setCreatorId(getUserId());
        mdmPush.setCreateBy(getNickName());
        mdmPush.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(mdmPushService.createMdmPush(mdmPush));
    }

    @Operation(summary = "修改主数据推送")
    @PreAuthorize("@ss.hasPermi('mdm:push:edit')")
    @Log(title = "主数据推送", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody MdmPushSaveReqVO mdmPush) {
        mdmPush.setUpdatorId(getUserId());
        mdmPush.setUpdateBy(getNickName());
        mdmPush.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(mdmPushService.updateMdmPush(mdmPush));
    }

    @Operation(summary = "删除主数据推送")
    @PreAuthorize("@ss.hasPermi('mdm:push:remove')")
    @Log(title = "主数据推送", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(mdmPushService.removeMdmPush(Arrays.asList(ids)));
    }


    @Operation(summary = "手动推送")
    @PreAuthorize("@ss.hasPermi('mdm:push:push')")
    @Log(title = "手动推送", businessType = BusinessType.UPDATE)
    @PostMapping("/push/{id}")
    public CommonResult push(@PathVariable Long id) {
        mdmPushService.push(id, MdmPushTriggerTypeEnum.MANUAL);
        return CommonResult.toAjax(true);
    }

    @Operation(summary = "重试推送")
    @PreAuthorize("@ss.hasPermi('mdm:push:push')")
    @Log(title = "重试推送", businessType = BusinessType.UPDATE)
    @PostMapping("/restPush/{id}")
    public CommonResult restPush(@PathVariable Long id) {
        mdmPushService.push(id, MdmPushTriggerTypeEnum.RETRY);
        return CommonResult.toAjax(true);
    }


    @PostMapping("/demo")
    public CommonResult demo() {
        Map<String, Object> data = new HashMap<>();
        data.put("ID", 1);
        data.put("NAME", "张三");
        data.put("AGE", 12);
        data.put("DEL_FLAG", "0");
        data.put("VALID_FLAG", "1");
        mdmIncrementalPushService.pushAfterCommit(1L, data);
        return CommonResult.toAjax(true);
    }

    @PostMapping("/pushData")
    public JSONObject pushData(@RequestBody JSONObject pushData) {
        JSONObject result = new JSONObject();
        JSONObject data = new JSONObject();
        Integer successCount = 0;
        Integer failCount = 0;
        String message = "操作成功！";
        Boolean success = true;
        if (pushData != null && pushData.containsKey("data")) {
            log.info(pushData.toJSONString());
            JSONArray jsonArray = pushData.getJSONArray("data");
            successCount = jsonArray.size();
        } else {
            message = "操作失败！";
            success = false;
        }
        data.put("successCount", successCount);
        data.put("failCount", failCount);
        result.put("success", success);
        result.put("data", data);
        result.put("message", message);
        return result;
    }
}
