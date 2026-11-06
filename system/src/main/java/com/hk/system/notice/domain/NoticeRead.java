package com.hk.system.notice.domain;

import com.hk.common.core.web.domain.BaseEntity;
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
@TableName(value = "sys_notice_read", excludeProperty = {"status", "createBy", "createTime", "updateBy", "updateTime", "remark"})
public class NoticeRead extends BaseEntity {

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
                .append("id", getId())
                .append("noticeId", getNoticeId())
                .append("userId", getUserId())
                .append("readTime", getReadTime())
                .toString();
    }

}
