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

package tech.qiantong.qdata.module.da.controller.admin.term;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.da.controller.admin.term.vo.DaTermCatPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.term.vo.DaTermCatRespVO;
import tech.qiantong.qdata.module.da.controller.admin.term.vo.DaTermCatSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.term.DaTermCatDO;
import tech.qiantong.qdata.module.da.service.term.DaTermCatService;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/da/termCat")
@RequiredArgsConstructor
public class DaTermCatController extends BaseController {
    private final DaTermCatService categories;

    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('da:termCat:list')")
    public CommonResult<List<DaTermCatDO>> list(DaTermCatPageReqVO query) {
        return CommonResult.success(categories.list(query));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ss.hasPermi('da:termCat:query')")
    public CommonResult<DaTermCatDO> detail(@PathVariable("id") Long id) {
        return CommonResult.success(categories.get(id));
    }

    @PostMapping
    @PreAuthorize("@ss.hasPermi('da:termCat:add')")
    @Log(title = "术语类目管理", businessType = BusinessType.INSERT)
    public CommonResult<Long> create(@Validated(DaTermCatSaveReqVO.Create.class) @RequestBody DaTermCatSaveReqVO request) {
        return CommonResult.success(categories.create(request, getUserId(), getNickName()));
    }

    @PutMapping
    @PreAuthorize("@ss.hasPermi('da:termCat:edit')")
    @Log(title = "术语类目管理", businessType = BusinessType.UPDATE)
    public CommonResult<Integer> update(@Validated(DaTermCatSaveReqVO.Update.class) @RequestBody DaTermCatSaveReqVO request) {
        return CommonResult.toAjax(categories.update(request, getUserId(), getNickName()));
    }

    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPermi('da:termCat:remove')")
    @Log(title = "术语类目管理", businessType = BusinessType.DELETE)
    public CommonResult<Integer> delete(@PathVariable("ids") List<Long> ids) {
        return CommonResult.toAjax(categories.remove(ids));
    }

    @PostMapping("/export")
    @PreAuthorize("@ss.hasPermi('da:termCat:export')")
    @Log(title = "术语类目管理", businessType = BusinessType.EXPORT)
    public void export(HttpServletResponse response, DaTermCatPageReqVO query) {
        List<DaTermCatRespVO> rows = BeanUtils.toBean(categories.list(query), DaTermCatRespVO.class);
        new ExcelUtil<>(DaTermCatRespVO.class).exportExcel(response, rows, "业务术语类目");
    }

    @PostMapping("/importData")
    @PreAuthorize("@ss.hasPermi('da:termCat:import')")
    @Log(title = "术语类目管理", businessType = BusinessType.IMPORT)
    public AjaxResult importData(@RequestParam("file") MultipartFile file,
                                 @RequestParam(value = "updateSupport", defaultValue = "false") boolean updateSupport) throws Exception {
        try (InputStream input = file.getInputStream()) {
            List<DaTermCatRespVO> rows = new ExcelUtil<>(DaTermCatRespVO.class).importExcel(input);
            categories.importRows(rows, updateSupport, getUserId(), getNickName());
            return success("已导入 " + rows.size() + " 个术语类目");
        }
    }
}
