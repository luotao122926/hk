package com.hk.common.message.core.persistence.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 消息消费记录持久化实体。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("sys_message_consume")
public class MessageConsume extends BaseEntity {

    /**
     * 消费记录主键。
     */
    @TableId(value = "consume_id", type = IdType.AUTO)
    private Long consumeId;

    /**
     * 消息标识。
     */
    private String messageId;

    /**
     * 消费者标识。
     */
    private String consumerCode;

    /**
     * 消费状态。
     */
    private String status;

    /**
     * 错误信息。
     */
    private String errorMessage;
}
