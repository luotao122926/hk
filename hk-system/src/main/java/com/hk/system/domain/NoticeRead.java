package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 公告已读记录表 sys_notice_read
 *
 * @author hk
 * @date 2026-08-06 17:09:17
 */
@Getter
@Setter
@TableName("sys_notice_read")
public class NoticeRead {

    /**
     * 主键
     */
    @TableId(value = "read_id", type = IdType.AUTO)
    private Long readId;

    /**
     * 公告ID
     */
    private Long noticeId;

    /**
     * 公告标题快照。
     */
    private String noticeTitle;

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
     * 阅读时间
     */
    private Date readTime;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("readId", getReadId())
                .append("noticeId", getNoticeId())
                .append("userId", getUserId())
                .append("readTime", getReadTime())
                .toString();
    }

}
