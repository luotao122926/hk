package com.hk.system.calculation.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 计算规则执行请求对象。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
@Getter
@Setter
public class CalculationRuleExecuteDTO {

    /**
     * 业务输入数据。
     */
    @NotNull(message = "输入数据不能为空")
    private Map<String, Object> input;
}
