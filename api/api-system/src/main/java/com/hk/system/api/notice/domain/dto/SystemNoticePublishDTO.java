package com.hk.system.api.notice.domain.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 系统定向通知发布数据。
 *
 * @param sourceType  通知来源类型
 * @param sourceId    来源业务幂等标识
 * @param title       通知标题
 * @param content     通知正文
 * @param receiverIds 接收用户标识集合
 * @param targetUrl   通知点击跳转地址
 * @author hk
 * @date 2026-09-23 13:49:21
 */
public record SystemNoticePublishDTO(
        String sourceType,
        String sourceId,
        String title,
        String content,
        List<String> receiverIds,
        String targetUrl) implements Serializable {

    /**
     * 发布接收用户集合，避免远程调用期间被修改。
     */
    public SystemNoticePublishDTO {
        receiverIds = receiverIds == null ? List.of() : List.copyOf(receiverIds);
    }
}
