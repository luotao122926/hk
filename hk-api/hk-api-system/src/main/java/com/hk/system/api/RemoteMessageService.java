package com.hk.system.api;

import com.hk.common.core.constant.ServiceNameConstants;
import com.hk.common.core.domain.R;
import com.hk.system.api.domain.SysMessageConsumeDTO;
import com.hk.system.api.domain.SysMessageOutboxDTO;
import com.hk.system.api.domain.vo.SysMessageTemplateVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 消息数据远程服务。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@FeignClient(contextId = "remoteMessageService", value = ServiceNameConstants.SYSTEM_SERVICE)
public interface RemoteMessageService {
    /**
     * 查询启用的消息模板。
     *
     * @param templateCode 模板编码
     * @param channel 消息通道
     * @return 模板数据
     */
    @PostMapping("/internal/message/template")
    R<SysMessageTemplateVO> findTemplate(
            @RequestParam("templateCode") String templateCode,
            @RequestParam("channel") String channel);

    /**
     * 保存消息发件箱记录。
     *
     * @param outbox 发件箱数据
     * @return 保存结果
     */
    @PostMapping("/internal/message/outbox")
    R<Boolean> saveOutbox(@RequestBody SysMessageOutboxDTO outbox);

    /**
     * 标记发件箱消息发送成功。
     *
     * @param messageId 消息标识
     * @param channel 消息通道
     * @return 处理结果
     */
    @PostMapping("/internal/message/outbox/success")
    R<Boolean> markOutboxSuccess(
            @RequestParam("messageId") String messageId,
            @RequestParam("channel") String channel);

    /**
     * 标记发件箱消息发送失败。
     *
     * @param messageId 消息标识
     * @param channel 消息通道
     * @param errorMessage 错误信息
     * @return 处理结果
     */
    @PostMapping("/internal/message/outbox/failure")
    R<Boolean> markOutboxFailure(
            @RequestParam("messageId") String messageId,
            @RequestParam("channel") String channel,
            @RequestParam("errorMessage") String errorMessage,
            @RequestParam(value = "nextRetryTime", required = false) String nextRetryTime);

    /**
     * 保存消息消费记录。
     *
     * @param consume 消费记录
     * @return 保存结果
     */
    @PostMapping("/internal/message/consume")
    R<Boolean> saveConsume(@RequestBody SysMessageConsumeDTO consume);

    /**
     * 判断消息是否已经消费成功。
     *
     * @param messageId 消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    @PostMapping("/internal/message/consumed")
    R<Boolean> consumed(
            @RequestParam("messageId") String messageId,
            @RequestParam("consumerCode") String consumerCode);
}
