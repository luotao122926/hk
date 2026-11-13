package com.hk.basicdata.resource.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 设备信息实体。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@Getter
@Setter
@TableName("equipment")
public class Equipment extends BaseEntity {

    /**
     * 设备代码。
     */
    private String equipmentCode;

    /**
     * 设备名称。
     */
    private String equipmentName;

    /**
     * 设备到货时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalTime;

    /**
     * 获取业务状态，并按当前业务规则校验。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
