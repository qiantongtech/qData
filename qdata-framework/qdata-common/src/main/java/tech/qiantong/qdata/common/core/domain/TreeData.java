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

package tech.qiantong.qdata.common.core.domain;

import com.alibaba.fastjson2.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * <P>
 * 用途:数结构数据
 * </p>
 *
 * @author: FXB
 * @create: 2026-04-26 10:23
 **/
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class TreeData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 节点ID
     */
    private Long id;

    /**
     * 父节点ID（可空）
     */
    private Long parentId;

    /**
     * 节点名称
     */
    private String name;

    /**
     * 节点类型
     */
    private String type;

    /**
     * 其他扩展数据
     */
    private JSONObject otherData;

    /**
     * 子节点
     */
    private List<TreeData> children;

    /**
     * 为 ODS 分类树节点补齐唯一标识及父节点标识，保证返回数据能够正确还原层级关系。
     */
    public static void generateCatTreeIds(Collection<TreeData> rootNodes) {
        if (CollectionUtils.isEmpty(rootNodes)) {
            return;
        }
        long[] nextId = {1L};
        for (TreeData rootNode : rootNodes) {
            rootNode.setId(nextId[0]++);
            rootNode.setParentId(null);
            generateCatChildrenIds(rootNode, rootNode.getChildren(), nextId);
        }
    }

    /**
     * 递归生成子节点 ID，并将直接父节点 ID 写入 parentId。
     */
    public static void generateCatChildrenIds(TreeData parentNode, List<TreeData> children, long[] nextId) {
        if (CollectionUtils.isEmpty(children)) {
            return;
        }
        for (TreeData child : children) {
            child.setId(nextId[0]++);
            child.setParentId(parentNode.getId());
            generateCatChildrenIds(child, child.getChildren(), nextId);
        }
    }
}
