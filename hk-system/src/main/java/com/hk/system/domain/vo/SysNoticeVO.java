package com.hk.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SysNoticeVO extends BaseEntity {
    private static final long serialVersionUID = 1L;
    private Long noticeId;
    private String noticeTitle;
    private String noticeType;
    private String noticeContent;
    private String status;
    @JsonProperty("isRead")
    private boolean isRead;

    public boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }
}
