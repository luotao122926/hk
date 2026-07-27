package com.hk.algorithm.completion;

import com.hk.algorithm.domain.enums.AlgorithmCompletionMode;
import com.hk.algorithm.domain.model.AlgorithmCompletionEvent;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 算法完成事件发送策略注册中心。
 *
 * @author hk
 * @date 2026-07-27 20:00:00
 */
@Component
public class AlgorithmCompletionSenderRegistry {
    /**
     * 完成方式与发送策略映射。
     */
    private final Map<AlgorithmCompletionMode, AlgorithmCompletionSender> senders =
            new EnumMap<>(AlgorithmCompletionMode.class);

    /**
     * 创建完成事件发送策略注册中心。
     *
     * @param senderList 完成事件发送策略列表
     */
    public AlgorithmCompletionSenderRegistry(List<AlgorithmCompletionSender> senderList) {
        senderList.forEach(sender -> senders.put(sender.getMode(), sender));
    }

    /**
     * 按配置发送算法完成事件，单个通道失败不会阻止其他通道发送。
     *
     * @param modes 完成事件发送方式列表
     * @param event 算法完成事件
     */
    public void send(List<AlgorithmCompletionMode> modes, AlgorithmCompletionEvent event) {
        ServiceException failure = null;
        for (AlgorithmCompletionMode mode : modes) {
            AlgorithmCompletionSender sender = senders.get(mode);
            if (sender == null) {
                failure = new ServiceException("未注册算法完成事件发送策略: " + mode);
                continue;
            }
            try {
                sender.send(event);
            } catch (Exception exception) {
                failure = new ServiceException("发送算法完成事件失败: " + mode + ", " + exception.getMessage());
            }
        }
        if (failure != null) {
            throw failure;
        }
    }
}
