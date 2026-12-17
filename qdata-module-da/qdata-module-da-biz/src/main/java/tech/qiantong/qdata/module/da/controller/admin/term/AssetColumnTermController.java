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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.controller.admin.term.vo.DaTermPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.term.vo.DaTermSaveReqVO;
import tech.qiantong.qdata.module.da.controller.admin.termColumnRel.vo.DaTermColumnRelSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.term.DaTermCatDO;
import tech.qiantong.qdata.module.da.dal.dataobject.term.DaTermDO;
import tech.qiantong.qdata.module.da.dal.dataobject.termColumnRel.DaTermColumnRelDO;
import tech.qiantong.qdata.module.da.dal.mapper.term.DaTermCatMapper;
import tech.qiantong.qdata.module.da.dal.mapper.term.DaTermMapper;
import tech.qiantong.qdata.module.da.dal.mapper.termColumnRel.DaTermColumnRelMapper;
import tech.qiantong.qdata.module.da.service.assetColumn.IDaAssetColumnService;
import javax.validation.Valid;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/da")
@RequiredArgsConstructor
public class AssetColumnTermController extends BaseController {
    private final DaTermMapper termMapper;
    private final DaTermCatMapper categoryMapper;
    private final IDaAssetColumnService columnService;
    private final DaTermColumnRelMapper termRelationMapper;

    @GetMapping("/term/list")
    @PreAuthorize("@ss.hasPermi('da:term:list')")
    public CommonResult<PageResult<DaTermDO>> terms(DaTermPageReqVO query) {
        return CommonResult.success(termMapper.selectPage(query));
    }

    @GetMapping("/term/{id}")
    @PreAuthorize("@ss.hasPermi('da:term:query')")
    public CommonResult<DaTermDO> term(@PathVariable("id") Long id) {
        DaTermDO term = termMapper.selectById(id);
        if (term == null) {
            throw new ServiceException("术语不存在");
        }
        if (term.getCatCode() != null) {
            DaTermCatDO category = categoryMapper.selectOne(DaTermCatDO::getCode, term.getCatCode());
            if (category != null) {
                term.setCatName(category.getName());
            }
        }
        return CommonResult.success(term);
    }

    @PostMapping("/term")
    @PreAuthorize("@ss.hasPermi('da:term:add')")
    public CommonResult<Long> createTerm(@RequestBody @Valid DaTermSaveReqVO request) {
        DaTermCatDO category = categoryMapper.selectOne("code", request.getCatCode());
        if (category == null) {
            throw new ServiceException("术语类目不存在");
        }
        DaTermDO term = BeanUtils.toBean(request, DaTermDO.class);
        term.setId(null);
        term.setCatName(category.getName());
        term.setCreatorId(getUserId());
        term.setCreateBy(getNickName());
        term.setCreateTime(new Date());
        termMapper.insert(term);
        return CommonResult.success(term.getId());
    }

    @PutMapping("/term")
    @PreAuthorize("@ss.hasPermi('da:term:edit')")
    @Log(title = "术语管理", businessType = BusinessType.UPDATE)
    public CommonResult<Integer> updateTerm(@RequestBody @Valid DaTermSaveReqVO request) {
        if (request.getId() == null) {
            throw new ServiceException("请选择要修改的术语");
        }
        String status = request.getStatus();
        if (status != null && !"0".equals(status) && !"1".equals(status)) {
            throw new ServiceException("术语状态无效");
        }
        String catCode = request.getCatCode();
        if (catCode != null && categoryMapper.selectOne(DaTermCatDO::getCode, catCode) == null) {
            throw new ServiceException("术语类目不存在");
        }
        DaTermDO changes = DaTermDO.builder()
                .id(request.getId())
                .name(request.getName())
                .code(request.getCode())
                .description(request.getDescription())
                .catCode(catCode)
                .alias(request.getAlias())
                .nearSynonyms(request.getNearSynonyms())
                .synonyms(request.getSynonyms())
                .status(status)
                .build();
        changes.setRemark(request.getRemark());
        changes.setUpdatorId(getUserId());
        changes.setUpdateBy(getNickName());
        changes.setUpdateTime(new Date());
        return CommonResult.toAjax(termMapper.updateById(changes));
    }

    @DeleteMapping("/term/{ids}")
    @PreAuthorize("@ss.hasPermi('da:term:remove')")
    @Log(title = "术语管理", businessType = BusinessType.DELETE)
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<Integer> deleteTerms(@PathVariable("ids") List<Long> ids) {
        Set<Long> termIds = new LinkedHashSet<>(ids);
        if (termIds.isEmpty() || termIds.contains(null)) {
            throw new ServiceException("请选择要删除的术语");
        }
        // 与绑定资产字段使用同一组术语行锁，避免检查后又被引用。
        List<DaTermDO> terms = termMapper.selectForUpdate(termIds);
        if (terms.size() != termIds.size()) {
            throw new ServiceException("术语不存在");
        }
        if (terms.stream().anyMatch(term -> "1".equals(term.getStatus()))) {
            throw new ServiceException("请先禁用术语再删除");
        }
        List<String> relationTermIds = termIds.stream().map(String::valueOf).collect(Collectors.toList());
        if (termRelationMapper.exists(Wrappers.<DaTermColumnRelDO>lambdaQuery()
                .in(DaTermColumnRelDO::getTermId, relationTermIds))) {
            throw new ServiceException("存在资产字段信息，不允许删除");
        }
        return CommonResult.toAjax(termMapper.deleteBatchIds(termIds));
    }

    @PostMapping("/termColumnRel")
    @PreAuthorize("@ss.hasPermi('da:assetColumn:edit')")
    public CommonResult<Long> bindTerms(@RequestBody @Valid DaTermColumnRelSaveReqVO request) {
        columnService.replaceTerms(request.getColumnId(), request.getTermIds());
        return CommonResult.success(1L);
    }
}
