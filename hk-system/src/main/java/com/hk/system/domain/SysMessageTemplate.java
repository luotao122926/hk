package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 消息模板实体。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Data
@TableName("sys_message_template")
public class SysMessageTemplate extends BaseEntity {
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
