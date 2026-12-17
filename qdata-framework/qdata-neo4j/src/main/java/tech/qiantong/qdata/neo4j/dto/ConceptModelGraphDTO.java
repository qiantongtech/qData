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

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/** 与概念模型附件的 data 结构一致，不暴露 Neo4j 内部 ID。 */
@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
@Schema(description = "概念模型图谱查询结果")
public class ConceptModelGraphDTO {
    @Schema(description = "当前实体标识；指定 entityId 且查到节点时为 entity:ID，其余为 null", example = "entity:1001", nullable = true)
    private String rootGraphId;
    @Schema(description = "本批返回的实体节点集合；未指定 limit 时最多 6 个，拖动仅返回本批新增节点")
    private List<Node> nodes = new ArrayList<>();
    @ArraySchema(arraySchema = @Schema(description = "节点集合内实际关系；拖动时至少一端为新增节点；sortOrder、processEntityId 按关系类型返回"))
    private List<Rel> rels = new ArrayList<>();
    @Schema(description = "本次响应是否为空：nodes 和 rels 同时为空时为 true，不表示累计画布为空", example = "false")
    private boolean empty = true;
    @Schema(description = "当前筛选范围内是否还有后续节点；为 true 时可使用 nextCursor 继续查询", example = "true")
    private boolean hasMore;
    @Schema(description = "下一批分页游标，前端原样回传到 cursor；末页为 null", nullable = true)
    private String nextCursor;
    @Schema(description = "是否截断结果；当前成功响应为 false，节点或关系超出保护上限时直接报错", example = "false")
    private boolean truncated;
    @Schema(description = "结果提示信息，当前正常响应为 null", nullable = true)
    private String message;

    @Data
    @JsonInclude(JsonInclude.Include.ALWAYS)
    @Schema(description = "概念模型业务实体节点")
    public static class Node {
        @Schema(description = "图谱节点唯一标识，格式 entity:业务实体ID", example = "entity:1001")
        private String graphId;
        @Schema(description = "业务实体 ID，对应 DM_ENTITY.ID，不是 Neo4j 内部 ID", example = "1001")
        private Long entityId;
        @Schema(description = "业务实体中文名称", example = "客户")
        private String name;
        @Schema(description = "业务实体英文名称", example = "customer")
        private String engName;
        @Schema(description = "节点类型：COMMON_OBJECT 普通对象、HIERARCHICAL_OBJECT 层级对象、BUSINESS_EVENT 业务事件、BUSINESS_PROCESS 业务流程",
                allowableValues = {"COMMON_OBJECT", "HIERARCHICAL_OBJECT", "BUSINESS_EVENT", "BUSINESS_PROCESS"}, example = "COMMON_OBJECT")
        private String nodeType;
        @Schema(description = "节点类型中文名称", example = "普通对象")
        private String nodeTypeLabel;
        @Schema(description = "实体状态：ONLINE 上线、OFFLINE 下线", allowableValues = {"ONLINE", "OFFLINE"}, example = "ONLINE")
        private String status;
        @Schema(description = "当前筛选范围内是否还有累计集合之外的直接关联节点；仅作提示，不自动扩展节点", example = "true")
        private boolean expandable;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "概念模型关系")
    public static class Rel {
        @Schema(description = "关系唯一标识：rel:类型:来源ID:目标ID；EVENT_FLOW 为 rel:EVENT_FLOW:流程ID:前事件ID:后事件ID", example = "rel:INHERITS_FROM:1002:1001")
        private String graphId;
        @Schema(description = "来源节点 graphId；增量响应可引用此前已加载节点", example = "entity:1002")
        private String source;
        @Schema(description = "来源实体名称", example = "会员")
        private String sourceName;
        @Schema(description = "目标节点 graphId；增量响应可引用此前已加载节点", example = "entity:1001")
        private String target;
        @Schema(description = "目标实体名称", example = "客户")
        private String targetName;
        @Schema(description = "关系类型：继承（子→父）、关联（来源→目标）、包含（流程→事件）、前序后续（前序→当前流程）、流转（前事件→后事件）",
                allowableValues = {"INHERITS_FROM", "RELATED_TO", "CONTAINS_EVENT", "PRECEDES", "EVENT_FLOW"}, example = "INHERITS_FROM")
        private String type;
        @Schema(description = "关系中文名称：继承关系、关联关系、包含关系、前序后续关系、流转关系", example = "继承关系")
        private String label;
        @Schema(description = "排序序号，从 0 开始；仅 CONTAINS_EVENT、PRECEDES 关系返回", example = "0")
        private Long sortOrder;
        @Schema(description = "流转所属业务流程实体 ID，仅 EVENT_FLOW 关系返回", example = "4001")
        private Long processEntityId;
    }

}
