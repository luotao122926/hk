package com.hk.system.notice.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.user.domain.vo.UserVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 公告已读记录表 sys_notice_read
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Getter
@Setter
public class NoticeReadVO extends BaseVO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 公告ID
     */
    private Long noticeId;

    /**
     * 公告标题快照。
     */
    private String noticeTitle;

    /**
     * 已读公告。
     */
    private NoticeVO notice;

    /**
     * 用户ID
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
     * 阅读用户。
     */
    private UserVO user;

    /**
     * 阅读时间
     */
    private Date readTime;

}
