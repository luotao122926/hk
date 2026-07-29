package com.hk.algorithm.domain.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.enums.AlgorithmMessageScene;
import lombok.Getter;
import lombok.Setter;

/**
 * 算法统一生命周期消息。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
@Getter
@Setter
public class AlgorithmMessage {

    /**
     * 算法执行日志主键。
     */
    private Long executionId;

    /**
     * 算法消息场景。
     */
    private AlgorithmMessageScene scene;

    /**
     * 输入组装等场景使用的业务数据。
     */
    private JsonNode payload;

    /**
     * 算法进程完成结果编码。
     */
    private String resultCode;
}
