package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.core.xss.Xss;
import com.hk.system.enums.NoticeType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 通知公告表 sys_notice
 *
 * @author hk
 * @date 2026-08-11 09:38:48
 */
@Getter
@Setter
@TableName("sys_notice")
public class Notice extends BaseEntity {

    /**
     * 公告ID
     */
    @TableId(value = "notice_id", type = IdType.AUTO)
    @Excel(name = "公告编号", converter = NumericExcelConverter.class)
    private Long noticeId;

    /**
     * 公告标题
     */
    @Xss(message = "公告标题不能包含脚本字符")
    @NotBlank(message = "公告标题不能为空")
    @Size(min = 0, max = 50, message = "公告标题不能超过50个字符")
    @Excel(name = "公告标题")
    private String noticeTitle;

    /**
     * 公告类型
     */
    @Excel(name = "公告类型", converter = EnumExcelConverter.class, enumClass = NoticeType.class)
    private String noticeType;

    /**
     * 公告内容
     */
    @Excel(name = "公告内容")
    private String noticeContent;

    /**
     * 公告状态
     */
    @Excel(name = "公告状态", converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

    /**
     * 通知来源类型，空值表示人工发布的系统公告。
     */
    private String sourceType;

    /**
     * 来源业务幂等标识。
     */
    private String sourceId;

    /**
     * 定向接收用户标识 JSON，空值表示全部用户可见。
     */
    private String receiverIdsJson;

    /**
     * 通知点击跳转地址。
     */
    private String targetUrl;

    /**
     * 是否已读
     */
    @TableField(exist = false)
    @JsonProperty("isRead")
    private boolean isRead;

    public boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("noticeId", getNoticeId())
                .append("noticeTitle", getNoticeTitle())
                .append("noticeType", getNoticeType())
                .append("noticeContent", getNoticeContent())
                .append("status", getStatus())
                .append("sourceType", getSourceType())
                .append("sourceId", getSourceId())
                .append("receiverIdsJson", getReceiverIdsJson())
                .append("targetUrl", getTargetUrl())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
