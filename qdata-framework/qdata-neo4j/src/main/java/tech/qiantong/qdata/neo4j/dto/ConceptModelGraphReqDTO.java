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

package tech.qiantong.qdata.neo4j.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/** 概念模型节点集合查询；entityId 为精确条件，不展开邻居。 */
@Data
@Schema(description = "概念模型图谱查询参数，所有筛选条件按 AND 组合")
public class ConceptModelGraphReqDTO {
    @Schema(description = "数据板块 ID，可选，精确筛选，必须大于 0", example = "10")
    private Long dataSectionId;
    @Schema(description = "主题域 ID，可选，精确筛选，不自动包含子主题域，必须大于 0", example = "20")
    private Long themeDomainId;
    @Schema(description = "业务实体起点 ID，可选，查询直接五种关系的一跳节点；流程包含事件按 sortOrder 排序，不递归扩展", example = "1001")
    private Long entityId;
    @Schema(description = "加载模式：INITIAL 首屏、CLICK 筛选、DRAG 拖动；省略时有 cursor 判为 DRAG，有筛选判为 CLICK，其余判为 INITIAL",
            allowableValues = {"INITIAL", "CLICK", "DRAG"}, example = "INITIAL")
    private String mode;
    @Schema(description = "每批最多返回的实体数", minimum = "1", maximum = "100", example = "6", defaultValue = "6")
    private Integer limit;
    @Schema(description = "纯数字字符串游标；普通查询为最后实体 ID，指定实体查询为已返回邻居数量；切换筛选时清空", example = "1012")
    private String cursor;
    /** 可选：已加载节点，用于显式指定累计集合；未传时根据筛选条件和游标恢复。 */
    @Schema(description = "已加载节点 graphId 数组，可选，例如 entity:1001；不传或为空时按筛选条件和 cursor 恢复累计节点范围")
    private List<String> excludeNodeIds;
    /** 可选：已加载边，进一步排除重复关系。 */
    @Schema(description = "已加载关系 graphId 数组，可选，例如 rel:INHERITS_FROM:1002:1001，用于额外去重；拖动无需必传")
    private List<String> excludeEdgeIds;
}
