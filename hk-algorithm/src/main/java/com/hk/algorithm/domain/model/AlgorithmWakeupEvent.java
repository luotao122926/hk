package com.hk.algorithm.domain.model;

import lombok.Getter;
import lombok.Setter;

/**
 * 算法串行分组调度唤醒事件。
 *
 * @author hk
 * @date 2026-07-27 18:20:00
 */
@Getter
@Setter
public class AlgorithmWakeupEvent {
    /**
     * 串行执行分组标识。
     */
    private String laneKey;
    /**
     * 触发唤醒的执行日志主键。
     */
    private Long executionId;
}
