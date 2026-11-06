package com.hk.system.notice.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 公告已读记录请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class NoticeReadDTO extends BaseQueryDTO {

    /**
     * 公告标识。
     */
    private Long noticeId;

    /**
     * 公告标题快照。
     */
    private String noticeTitle;

    /**
     * 用户标识。
     */
    private Long userId;

    /**
     * 用户账号快照。
     */
    private String userName;

    /**
     * 用户名称快照。
     */
    private String nickName;

    /**
     * 阅读时间。
     */
    private Date readTime;

    /**
     * 阅读时间范围开始值。
     */
    private Date readTimeStart;

    /**
     * 阅读时间范围结束值。
     */
    private Date readTimeEnd;

}
