package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 公告已读记录表 sys_notice_read
 *
 * @author hk
 */
@Getter
@Setter
public class SysNoticeReadDTO extends BaseDTO {
    /**
     * 主键
     */
    private Long readId;

    /**
     * 公告ID
     */
    private Long noticeId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 阅读时间
     */
    private Date readTime;

}
