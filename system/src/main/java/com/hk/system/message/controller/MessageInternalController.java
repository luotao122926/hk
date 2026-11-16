package com.hk.system.message.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.security.web.annotation.ApiWhitelist;
import com.hk.system.api.message.domain.dto.MessageConsumeDTO;
import com.hk.system.api.message.domain.dto.MessageOutboxDTO;
import com.hk.system.api.message.domain.vo.MessageTemplateVO;
import com.hk.system.message.service.IMessageService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 消息内部远程接口。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@RestController
@RequestMapping("/internal/message")
public class MessageInternalController {
    @Resource
    private IMessageService messageService;

    /**
     * 查询启用模板。
     *
     * @param templateCode 模板编码
     * @param channel      消息通道
     * @return 模板结果
     */
    @ApiWhitelist
    @PostMapping("/findTemplate")
    public AjaxResult<MessageTemplateVO> findTemplate(
            @RequestParam("templateCode") String templateCode,
            @RequestParam("channel") String channel) {
        return AjaxResult.ok(messageService.findTemplate(templateCode, channel));
    }

    /**
     * 保存消息发件箱。
     *
     * @param outbox 发件箱数据
     * @return 保存结果
     */
    @ApiWhitelist
    @PostMapping("/saveOutbox")
    public AjaxResult<Boolean> saveOutbox(@RequestBody MessageOutboxDTO outbox) {
        return AjaxResult.ok(messageService.saveOutbox(outbox));
    }

    /**
     * 标记发件箱消息正在发送。
     *
     * @param deliveryId 物理投递标识
     * @return 处理结果
     */
    @ApiWhitelist
    @PostMapping("/markOutboxSending")
    public AjaxResult<Boolean> markOutboxSending(
            @RequestParam("deliveryId") String deliveryId) {
        return AjaxResult.ok(messageService.markOutboxSending(deliveryId));
    }

    /**
     * 标记发件箱消息发送成功。
     *
     * @param deliveryId 物理投递标识
     * @return 处理结果
     */
    @ApiWhitelist
    @PostMapping("/markOutboxSuccess")
    public AjaxResult<Boolean> markOutboxSuccess(
            @RequestParam("deliveryId") String deliveryId) {
        return AjaxResult.ok(messageService.markOutboxSuccess(deliveryId));
    }

    /**
     * 标记发件箱消息发送失败。
     *
     * @param deliveryId   物理投递标识
     * @param errorMessage 错误信息
     * @return 处理结果
     */
    @ApiWhitelist
    @PostMapping("/markOutboxFailure")
    public AjaxResult<Boolean> markOutboxFailure(
            @RequestParam("deliveryId") String deliveryId,
            @RequestParam("errorMessage") String errorMessage) {
        return AjaxResult.ok(messageService.markOutboxFailure(deliveryId, errorMessage));
    }

    /**
     * 原子领取物理投递的消费处理权。
     *
     * @param deliveryId 物理投递标识
     * @return 消费领取结果编码
     */
    @ApiWhitelist
    @PostMapping("/claimConsume")
    public AjaxResult<String> claimConsume(@RequestParam("deliveryId") String deliveryId) {
        return AjaxResult.ok(messageService.claimConsume(deliveryId));
    }

    /**
     * 更新物理投递的消费状态。
     *
     * @param deliveryId   物理投递标识
     * @param status       消费状态
     * @param errorMessage 消费失败原因
     * @return 处理结果
     */
    @ApiWhitelist
    @PostMapping("/markConsumeStatus")
    public AjaxResult<Boolean> markConsumeStatus(
            @RequestParam("deliveryId") String deliveryId,
            @RequestParam("status") String status,
            @RequestParam(value = "errorMessage", required = false) String errorMessage) {
        return AjaxResult.ok(messageService.markConsumeStatus(deliveryId, status, errorMessage));
    }

    /**
     * 保存消息消费记录。
     *
     * @param consume 消费记录
     * @return 保存结果
     */
    @ApiWhitelist
    @PostMapping("/saveConsume")
    public AjaxResult<Boolean> saveConsume(@RequestBody MessageConsumeDTO consume) {
        return AjaxResult.ok(messageService.saveConsume(consume));
    }

    /**
     * 判断消息是否已经消费成功。
     *
     * @param messageId    消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    @ApiWhitelist
    @PostMapping("/consumed")
    public AjaxResult<Boolean> consumed(
            @RequestParam("messageId") String messageId,
            @RequestParam("consumerCode") String consumerCode) {
        return AjaxResult.ok(messageService.consumed(messageId, consumerCode));
    }
}
