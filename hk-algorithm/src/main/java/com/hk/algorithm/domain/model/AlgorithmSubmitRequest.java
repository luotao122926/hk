package com.hk.algorithm.domain.model;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 算法执行提交请求。
 *
 * @author hk
 * @date 2026-07-27 17:20:00
 */
@Getter
@Setter
public class AlgorithmSubmitRequest {
    /**
     * 调用方生成的幂等请求标识。
     */
    @NotBlank(message = "请求标识不能为空")
    private String requestId;
    /**
     * 算法编码。
     */
    @NotBlank(message = "算法编码不能为空")
    private String algorithmCode;
    /**
     * 算法版本。
     */
    private String algorithmVersion;
    /**
     * 业务类型。
     */
    @NotBlank(message = "业务类型不能为空")
    private String businessType;
    /**
     * 业务主键。
     */
    private String businessId;
    /**
     * 串行执行分组标识。
     */
    @NotBlank(message = "串行分组标识不能为空")
    private String laneKey;
    /**
     * 算法输入业务数据。
     */
    @NotNull(message = "算法输入数据不能为空")
    private JsonNode inputData;
    /**
     * 调用入口类型。
     */
    private String invocationMode;
    /**
     * 调度触发方式。
     */
    private String dispatchMode;
    /**
     * 完成事件发送方式列表。
     */
    private String completionModes;
    /**
     * Feign 完成回调配置编码。
     */
    private String callbackCode;
    /**
     * 文件存储策略类型。
     */
    private String storageType;
    /**
     * 文件读取方式。
     */
    private String readMode;
    /**
     * 是否在业务结果解析完成后写入系统提示消息。
     */
    private Boolean notifyEnabled;
    /**
     * 系统消息提示类型，为空时使用模块默认配置。
     */
    private String messagePromptType;
}
