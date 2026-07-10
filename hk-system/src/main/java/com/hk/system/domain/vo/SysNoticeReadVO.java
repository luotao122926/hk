package com.hk.system.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class SysNoticeReadVO {
    private Long readId;
    private Long noticeId;
    private Long userId;
    private Date readTime;
}
