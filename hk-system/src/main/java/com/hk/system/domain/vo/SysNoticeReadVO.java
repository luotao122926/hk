package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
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
public class SysNoticeReadVO extends BaseVO {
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
