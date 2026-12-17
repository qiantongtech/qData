package tech.qiantong.qdata.module.dpp.controller.admin.etl.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 正在运行的任务实例摘要。
 */
@Getter
@AllArgsConstructor
@Schema(description = "正在运行的任务实例")
public class DppEtlRunTaskInstanceRespVO {

    @Schema(description = "实例 ID")
    private final Long id;

    @Schema(description = "同步后的实例状态")
    private final String status;
}
