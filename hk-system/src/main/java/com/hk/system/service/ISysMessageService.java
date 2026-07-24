package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.api.domain.SysMessageConsumeDTO;
import com.hk.system.api.domain.SysMessageOutboxDTO;
import com.hk.system.api.domain.vo.SysMessageTemplateVO;
import com.hk.system.domain.SysMessageTemplate;
import com.hk.system.domain.SysMessageOutbox;
import com.hk.system.domain.dto.SysMessageOutboxQueryDTO;

import java.util.List;

/**
 * 消息数据管理服务。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public interface ISysMessageService extends IService<SysMessageTemplate> {
    /**
     * 查询启用的模板。
     *
     * @param templateCode 模板编码
     * @param channel 消息通道
     * @return 模板数据
     */
    SysMessageTemplateVO findTemplate(String templateCode, String channel);

    /**
     * 保存发件箱记录。
     *
     * @param outbox 发件箱数据
     * @return 保存结果
     */
    boolean saveOutbox(SysMessageOutboxDTO outbox);

    /**
     * 查询发件箱列表。
     *
     * @param query 查询条件
     * @return 发件箱实体列表
     */
    List<SysMessageOutbox> selectOutboxList(SysMessageOutboxQueryDTO query);

    /**
     * 标记发件箱消息发送成功。
     *
     * @param messageId 消息标识
     * @param channel 消息通道
     * @return 处理结果
     */
    boolean markOutboxSuccess(String messageId, String channel);

    /**
     * 标记发件箱消息发送失败。
     *
     * @param messageId 消息标识
     * @param channel 消息通道
     * @param errorMessage 错误信息
     * @param nextRetryTime 下次重试时间
     * @return 处理结果
     */
    boolean markOutboxFailure(String messageId, String channel, String errorMessage, java.time.LocalDateTime nextRetryTime);

    /**
     * 将发件箱消息重新放入待发送队列。
     *
     * @param outboxId 发件箱主键
     * @return 处理结果
     */
    boolean resendOutbox(Long outboxId);

    /**
     * 保存消费记录。
     *
     * @param consume 消费记录
     * @return 保存结果
     */
    boolean saveConsume(SysMessageConsumeDTO consume);

    /**
     * 判断消息是否已经消费成功。
     *
     * @param messageId 消息标识
     * @param consumerCode 消费者标识
     * @return 是否已消费
     */
    boolean consumed(String messageId, String consumerCode);
}
