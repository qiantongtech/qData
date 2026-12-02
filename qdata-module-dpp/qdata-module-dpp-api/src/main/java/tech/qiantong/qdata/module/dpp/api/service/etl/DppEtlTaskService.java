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

package tech.qiantong.qdata.module.dpp.api.service.etl;

import java.util.List;

public interface DppEtlTaskService {

    /**
     * Check if datasource primary key set is referenced
     * @param datasourceIdList Datasource ID list
     * @return Count
     */
    int checkTaskIdInDatasource(List<Long> datasourceIdList,List<Long> projectIdList);

    /**
     * Check if asset primary key set is referenced
     * @param assetIdList Asset primary key list
     * @return Count
     */
    int checkTaskIdInAsset(List<Long> assetIdList);

    /**
     * Count tasks under a category and all of its descendants.
     */
    long getCountByCatCode(String catCode, List<String> taskTypes);

    /**
     * Count tasks directly associated with a category.
     */
    long getCountByCatId(Long catId, List<String> taskTypes);

}
