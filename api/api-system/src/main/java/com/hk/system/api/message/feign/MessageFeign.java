package com.hk.system.api.message.feign;

import com.hk.common.core.constant.ServiceNameConstants;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.system.api.message.domain.dto.MessageConsumeDTO;
import com.hk.system.api.message.domain.dto.MessageOutboxDTO;
import com.hk.system.api.notice.domain.dto.SystemNoticePublishDTO;
import com.hk.system.api.message.domain.vo.MessageTemplateVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 消息数据远程调用契约。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@FeignClient(contextId = "messageFeign", value = ServiceNameConstants.SYSTEM_SERVICE)
public interface MessageFeign {
    /**
     * 查询启用的消息模板。
     *
     * @param templateCode 模板编码
     * @param channel      消息通道
     * @return 模板数据
     */
    @PostMapping("/internal/message/template")
    AjaxResult<MessageTemplateVO> findTemplate(
            @RequestParam("templateCode") String templateCode,
            @RequestParam("channel") String channel);

    /**
     * 保存消息发件箱记录。
     *
     * @param outbox 发件箱数据
     * @return 保存结果
     */
    @PostMapping("/internal/message/outbox")
    AjaxResult<Boolean> saveOutbox(@RequestBody MessageOutboxDTO outbox);

    /**
     * 标记发件箱消息正在发送。
     *
     * @param deliveryId 物理投递标识
     * @return 处理结果
     */
    @PostMapping("/internal/message/outbox/sending")
    AjaxResult<Boolean> markOutboxSending(
            @RequestParam("deliveryId") String deliveryId);

    /**
     * 标记发件箱消息发送成功。
     *
     * @param deliveryId 物理投递标识
     * @return 处理结果
     */
    @PostMapping("/internal/message/outbox/success")
    AjaxResult<Boolean> markOutboxSuccess(
            @RequestParam("deliveryId") String deliveryId);

    /**
     * 标记发件箱消息发送失败。
     *
     * @param deliveryId   物理投递标识
     * @param errorMessage 错误信息
     * @return 处理结果
     */
    @PostMapping("/internal/message/outbox/failure")
    AjaxResult<Boolean> markOutboxFailure(
            @RequestParam("deliveryId") String deliveryId,
            @RequestParam("errorMessage") String errorMessage);

    /**
     * 原子领取物理投递的消费处理权。
     *
     * @param deliveryId 物理投递标识
     * @return 消费领取结果编码
     */
    @PostMapping("/internal/message/outbox/consume/claim")
    AjaxResult<String> claimConsume(@RequestParam("deliveryId") String deliveryId);

    /**
     * 更新物理投递的消费状态。
     *
     * @param deliveryId   物理投递标识
     * @param status       消费状态
     * @param errorMessage 消费失败原因
     * @return 处理结果
     */
    @PostMapping("/internal/message/outbox/consume/status")
    AjaxResult<Boolean> markConsumeStatus(
            @RequestParam("deliveryId") String deliveryId,
            @RequestParam("status") String status,
            @RequestParam(value = "errorMessage", required = false) String errorMessage);

    /**
     * 保存消息消费记录。
     *
     * @param consume 消费记录
     * @return 保存结果
     */
    @PostMapping("/internal/message/consume")
    AjaxResult<Boolean> saveConsume(@RequestBody MessageConsumeDTO consume);

    /**
     * 判断消息是否已经消费成功。
     *
     * @param messageId    消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    @PostMapping("/internal/message/consumed")
    AjaxResult<Boolean> consumed(
            @RequestParam("messageId") String messageId,
            @RequestParam("consumerCode") String consumerCode);

    /**
     * 幂等发布一条定向系统通知。
     *
     * @param request 系统通知发布数据
     * @return 是否发布成功
     */
    @PostMapping("/internal/notice/publish")
    AjaxResult<Boolean> publish(@RequestBody SystemNoticePublishDTO request);
}
