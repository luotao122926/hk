package com.hk.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 通知公告表 sys_notice
 *
 * @author hk
 * @date 2026-09-23 13:49:21
 */
@Getter
@Setter
public class NoticeVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 公告ID
     */
    private Long noticeId;

    /**
     * 公告标题
     */
    private String noticeTitle;

    /**
     * 公告类型
     */
    private String noticeType;

    /**
     * 公告内容
     */
    private String noticeContent;

    /**
     * 公告状态
     */
    private String status;

    /**
     * 通知来源类型。
     */
    private String sourceType;

    /**
     * 通知点击跳转地址。
     */
    private String targetUrl;

    /**
     * 是否已读
     */
    @JsonProperty("isRead")
    private boolean isRead;

    public boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }
}
