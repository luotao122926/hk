package com.hk.basicdata.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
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
     * 数据主键。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
     * 启用状态，0表示启用，1表示停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
