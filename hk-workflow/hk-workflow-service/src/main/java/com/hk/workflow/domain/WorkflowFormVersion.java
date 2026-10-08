package com.hk.workflow.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流表单版本实体。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Getter
@Setter
@TableName("wf_form_version")
public class WorkflowFormVersion extends BaseEntity {
    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;
    /**
     * 版本标识。
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 所属流程定义标识。
     */
    private Long definitionId;
    /**
     * 版本号。
     */
    private Integer versionNo;
    /**
     * 版本状态。
     */
    private String versionStatus;
    /**
     * 完整字段和规则结构。
     */
    private String formSchemaJson;
    /**
     * 填写与详情布局。
     */
    private String layoutJson;
    /**
     * 乐观锁版本。
     */
    @Version
    private Integer version;
    /**
     * 发布人。
     */
    private String publishedBy;
    /**
     * 发布时间。
     */
    private Date publishedAt;
}
