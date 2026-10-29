package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.log.enums.BusinessStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 系统访问记录表 sys_logininfor
 *
 * @author hk
 * @date 2026-08-06 17:09:17
 */
@Getter
@Setter
@TableName("sys_logininfor")
public class Logininfor extends BaseEntity {

    /**
     * ID
     */
    @TableId(value = "info_id", type = IdType.AUTO)
    @Excel(name = "序号", converter = NumericExcelConverter.class)
    private Long infoId;

    /**
     * 用户账号
     */
    @Excel(name = "用户账号")
    private String userName;

    /**
     * 状态 0成功 1失败
     */
    @Excel(name = "状态", converter = EnumExcelConverter.class, enumClass = BusinessStatus.class)
    private String status;

    /**
     * 地址
     */
    @Excel(name = "地址")
    private String ipaddr;

    /**
     * 描述
     */
    @Excel(name = "描述")
    private String msg;

    /**
     * 访问时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "访问时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date accessTime;

}
