package com.hk.basicdata.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 物料替代料关系实体。
 *
 * @author hk
 * @date 2026-08-18 17:18:38
 */
@Getter
@Setter
@TableName("item_substitute")
public class ItemSubstitute extends BaseEntity {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 替代关系标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 原物料标识。
     */
    private Long itemId;

    /**
     * 原物料代码。
     */
    private String itemCode;

    /**
     * 原物料名称。
     */
    private String itemName;

    /**
     * 替代料标识。
     */
    private Long substituteItemId;

    /**
     * 替代料代码。
     */
    private String substituteItemCode;

    /**
     * 替代料名称。
     */
    private String substituteItemName;

    /**
     * 替代关系生效时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime effectiveTime;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
