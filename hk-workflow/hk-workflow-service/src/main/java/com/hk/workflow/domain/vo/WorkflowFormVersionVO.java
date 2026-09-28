package com.hk.workflow.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流表单版本响应对象。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Getter
@Setter
public class WorkflowFormVersionVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 表单版本标识。
     */
    private Long id;

    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 表单版本号。
     */
    private Integer versionNo;

    /**
     * 版本状态。
     */
    private String versionStatus;

    /**
     * 完整表单结构 JSON。
     */
    private String formSchemaJson;

    /**
     * 表单填写与详情布局 JSON。
     */
    private String layoutJson;

    /**
     * 乐观锁版本。
     */
    private Integer version;

    /**
     * 发布人标识。
     */
    private String publishedBy;

    /**
     * 发布时间。
     */
    private Date publishedAt;
}
