package com.hk.basicdata.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 设备信息请求对象。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@Getter
@Setter
public class EquipmentDTO extends BaseDTO {

    /**
     * 数据主键。
     */
    private Long id;

    /**
     * 设备代码。
     */
    @NotBlank(message = "设备代码不能为空")
    @Size(max = 64, message = "设备代码不能超过64个字符")
    private String equipmentCode;

    /**
     * 设备名称。
     */
    @NotBlank(message = "设备名称不能为空")
    @Size(max = 100, message = "设备名称不能超过100个字符")
    private String equipmentName;

    /**
     * 设备到货时间。
     */
    @NotNull(message = "到货时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalTime;

    /**
     * 设备到货时间范围开始值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalTimeStart;

    /**
     * 设备到货时间范围结束值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalTimeEnd;

    /**
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
