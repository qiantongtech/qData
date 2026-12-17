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

package tech.qiantong.qdata.quality.service.quality.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.quality.controller.qa.vo.DppEvaluateLogSaveReqVO;
import tech.qiantong.qdata.quality.dal.dataobject.quality.CheckErrorData;
import tech.qiantong.qdata.quality.dal.mapper.quality.CheckErrorDataMapper;
import tech.qiantong.qdata.quality.service.qa.IDppEvaluateLogService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class QualityErrorDataStore extends ServiceImpl<CheckErrorDataMapper, CheckErrorData> {
    private static final int SEARCH_BATCH_SIZE = 500;

    @Resource
    private IDppEvaluateLogService evaluateLogService;

    @Transactional(rollbackFor = Exception.class)
    public void saveEvaluation(DppEvaluateLogSaveReqVO report, List<JSONObject> errorRows) {
        Long reportId = evaluateLogService.createDppEvaluateLog(report);
        if (reportId == null) {
            throw new ServiceException("评测结果保存失败");
        }
        if (errorRows.isEmpty()) {
            return;
        }
        Date checkTime = new Date();
        List<CheckErrorData> details = errorRows.stream().map(row -> {
            String json = row.toJSONString();
            return CheckErrorData.builder()
                    .reportId(reportId)
                    .dataJsonStr(json)
                    .dataJsonStrOLd(json)
                    .count(report.getTotal().intValue())
                    .errorCount(report.getProblemTotal().intValue())
                    .time(checkTime)
                    .repair(0)
                    .remark("")
                    .build();
        }).collect(Collectors.toList());
        if (!saveBatch(details)) {
            throw new ServiceException("问题明细保存失败");
        }
    }

    public Page<CheckErrorData> readPage(Long reportId, PageRequest request, Map<String, Object> keywords) {
        Map<String, String> filters = new LinkedHashMap<>();
        if (keywords != null) {
            keywords.forEach((field, value) -> {
                if (value != null && !value.toString().trim().isEmpty()) {
                    filters.put(field, value.toString().toLowerCase(Locale.ROOT));
                }
            });
        }
        if (!filters.isEmpty()) {
            return searchPage(reportId, request, filters);
        }
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<CheckErrorData> page =
                page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                        request.getPageNumber() + 1L, request.getPageSize()), reportRows(reportId));
        page.getRecords().forEach(this::readJson);
        return new PageImpl<>(page.getRecords(), request, page.getTotal());
    }

    private Page<CheckErrorData> searchPage(Long reportId, PageRequest request, Map<String, String> filters) {
        List<CheckErrorData> matches = new ArrayList<>();
        long total = 0;
        Long lastId = null;
        List<CheckErrorData> batch;
        // Keep JSON field filtering portable across MySQL and DM8 and read only one batch at a time.
        do {
            batch = page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, SEARCH_BATCH_SIZE, false),
                    reportRows(reportId).gt(lastId != null, CheckErrorData::getId, lastId)).getRecords();
            for (CheckErrorData row : batch) {
                lastId = row.getId();
                JSONObject data = JSONObject.parseObject(row.getDataJsonStr());
                if (data != null && filters.entrySet().stream().anyMatch(filter -> {
                    String value = data.getString(filter.getKey());
                    return value != null && value.toLowerCase(Locale.ROOT).contains(filter.getValue());
                })) {
                    if (total >= request.getOffset() && matches.size() < request.getPageSize()) {
                        row.setJsonData(data);
                        row.setJsonDataOld(JSONObject.parseObject(row.getDataJsonStrOLd()));
                        matches.add(row);
                    }
                    total++;
                }
            }
        } while (batch.size() == SEARCH_BATCH_SIZE);
        return new PageImpl<>(matches, request, total);
    }

    private LambdaQueryWrapper<CheckErrorData> reportRows(Long reportId) {
        return Wrappers.lambdaQuery(CheckErrorData.class)
                .eq(CheckErrorData::getReportId, reportId)
                .orderByAsc(CheckErrorData::getId);
    }

    private void readJson(CheckErrorData row) {
        row.setJsonData(JSONObject.parseObject(row.getDataJsonStr()));
        row.setJsonDataOld(JSONObject.parseObject(row.getDataJsonStrOLd()));
    }
}
