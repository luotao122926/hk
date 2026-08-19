package com.hk.basicdata.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 组织信息实体。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
@Getter
@Setter
@TableName("organization")
public class Organization extends BaseEntity {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 组织标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 组织代码。
     */
    private String orgCode;

    /**
     * 组织名称。
     */
    private String orgName;

    /**
     * 上级组织标识，0表示根组织。
     */
    private Long parentId;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
