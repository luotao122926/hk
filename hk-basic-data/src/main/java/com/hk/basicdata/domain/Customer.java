package com.hk.basicdata.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 客户信息实体。
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
@Getter
@Setter
@TableName("customer")
public class Customer extends BaseEntity {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 客户标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 客户编码。
     */
    private String customerCode;

    /**
     * 客户名称。
     */
    private String customerName;

    /**
     * 客户等级。
     */
    private String customerLevel;

    /**
     * 联系方式，支持区号和手机号。
     */
    private String contactPhone;

    /**
     * 客户地址。
     */
    private String address;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
