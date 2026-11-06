package com.hk.system.message.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 消息发件箱查询请求对象。
 *
 * @author hk
 * @date 2026-07-24 18:30:00
 */
@Getter
@Setter
public class MessageOutboxQueryDTO extends BaseQueryDTO {

    /**
     * 消息唯一标识。
     */
    private String messageId;

    /**
     * 业务类型。
     */
    private String businessType;

    /**
     * 消息主题。
     */
    private String topic;

    /**
     * 消息通道。
     */
    private String channel;

}
