package com.hk.common.core.web.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 数据库实体公共查询条件，审计时间仅使用起止范围过滤。
 *
 * @author hk
 * @date 2026-11-02 11:00:00
 */
@Getter
@Setter
public class BaseQueryDTO extends BaseDTO {

    /**
     * 主键。
     */
    private Long id;

    /**
     * 主键列表。
     */
    private List<Long> ids;

    /**
     * 是否跳过当前服务查询的数据权限，默认否，仅供后端可信业务流程设置。
     * 不接收外部 JSON 参数；请求参数绑定入口也应禁止绑定此字段。
     */
    @JsonIgnore
    private boolean skipDataPermission = false;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间范围起点，包含该时刻。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeStart;

    /**
     * 创建时间范围终点，包含该时刻。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeEnd;

    /**
     * 更新人。
     */
    private String updateBy;

    /**
     * 更新时间范围起点，包含该时刻。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeStart;

    /**
     * 更新时间范围终点，包含该时刻。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeEnd;

}
