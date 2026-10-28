package com.hk.common.message.core.persistence.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 消息模板持久化实体。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("sys_message_template")
public class MessageTemplate extends BaseEntity {

    /**
     * 模板主键。
     */
    @TableId(value = "template_id", type = IdType.AUTO)
    private Long templateId;

    /**
     * 模板编码。
     */
    private String templateCode;

    /**
     * 消息通道。
     */
    private String channel;

    /**
     * 模板标题。
     */
    private String title;

    /**
     * 模板正文。
     */
    private String content;

    /**
     * 模板版本。
     */
    private Integer version;

    /**
     * 启用状态。
     */
    private String status;
}
