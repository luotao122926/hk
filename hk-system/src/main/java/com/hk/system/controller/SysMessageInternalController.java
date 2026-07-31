package com.hk.system.controller;

import com.hk.common.core.domain.R;
import com.hk.common.security.annotation.ApiWhitelist;
import com.hk.system.api.domain.SysMessageConsumeDTO;
import com.hk.system.api.domain.SysMessageOutboxDTO;
import com.hk.system.api.domain.vo.SysMessageTemplateVO;
import com.hk.system.service.ISysMessageService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消息内部远程接口。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@RestController
@RequestMapping("/internal/message")
public class SysMessageInternalController {
    /**
     * 消息数据服务。
     */
    @Resource
    private ISysMessageService messageService;

    /**
     * 查询启用模板。
     *
     * @param templateCode 模板编码
     * @param channel 消息通道
     * @return 模板结果
     */
    @ApiWhitelist
    @PostMapping("/template")
    public R<SysMessageTemplateVO> findTemplate(
            @RequestParam("templateCode") String templateCode,
            @RequestParam("channel") String channel) {
        return R.ok(messageService.findTemplate(templateCode, channel));
    }

    /**
     * 保存消息发件箱。
     *
     * @param outbox 发件箱数据
     * @return 保存结果
     */
    @ApiWhitelist
    @PostMapping("/outbox")
    public R<Boolean> saveOutbox(@RequestBody SysMessageOutboxDTO outbox) {
        return R.ok(messageService.saveOutbox(outbox));
    }

    /**
     * 标记发件箱消息正在发送。
     *
     * @param deliveryId 物理投递标识
     * @return 处理结果
     */
    @ApiWhitelist
    @PostMapping("/outbox/sending")
    public R<Boolean> markOutboxSending(
            @RequestParam("deliveryId") String deliveryId) {
        return R.ok(messageService.markOutboxSending(deliveryId));
    }

    /**
     * 标记发件箱消息发送成功。
     *
     * @param deliveryId 物理投递标识
     * @return 处理结果
     */
    @ApiWhitelist
    @PostMapping("/outbox/success")
    public R<Boolean> markOutboxSuccess(
            @RequestParam("deliveryId") String deliveryId) {
        return R.ok(messageService.markOutboxSuccess(deliveryId));
    }

    /**
     * 标记发件箱消息发送失败。
     *
     * @param deliveryId 物理投递标识
     * @param errorMessage 错误信息
     * @return 处理结果
     */
    @ApiWhitelist
    @PostMapping("/outbox/failure")
    public R<Boolean> markOutboxFailure(
            @RequestParam("deliveryId") String deliveryId,
            @RequestParam("errorMessage") String errorMessage) {
        return R.ok(messageService.markOutboxFailure(deliveryId, errorMessage));
    }

    /**
     * 原子领取物理投递的消费处理权。
     *
     * @param deliveryId 物理投递标识
     * @return 消费领取结果编码
     */
    @ApiWhitelist
    @PostMapping("/outbox/consume/claim")
    public R<String> claimConsume(@RequestParam("deliveryId") String deliveryId) {
        return R.ok(messageService.claimConsume(deliveryId));
    }

    /**
     * 更新物理投递的消费状态。
     *
     * @param deliveryId 物理投递标识
     * @param status 消费状态
     * @param errorMessage 消费失败原因
     * @return 处理结果
     */
    @ApiWhitelist
    @PostMapping("/outbox/consume/status")
    public R<Boolean> markConsumeStatus(
            @RequestParam("deliveryId") String deliveryId,
            @RequestParam("status") String status,
            @RequestParam(value = "errorMessage", required = false) String errorMessage) {
        return R.ok(messageService.markConsumeStatus(deliveryId, status, errorMessage));
    }

    /**
     * 保存消息消费记录。
     *
     * @param consume 消费记录
     * @return 保存结果
     */
    @ApiWhitelist
    @PostMapping("/consume")
    public R<Boolean> saveConsume(@RequestBody SysMessageConsumeDTO consume) {
        return R.ok(messageService.saveConsume(consume));
    }

    /**
     * 判断消息是否已经消费成功。
     *
     * @param messageId 消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    @ApiWhitelist
    @PostMapping("/consumed")
    public R<Boolean> consumed(
            @RequestParam("messageId") String messageId,
            @RequestParam("consumerCode") String consumerCode) {
        return R.ok(messageService.consumed(messageId, consumerCode));
    }
}
