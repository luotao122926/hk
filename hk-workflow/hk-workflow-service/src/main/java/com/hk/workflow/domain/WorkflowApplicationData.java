package com.hk.workflow.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流申请的字段及子数据集快照。
 *
 * @author hk
 * @date 2026-10-12 15:00:00
 */
@Getter
@Setter
@TableName("wf_application_data")
public class WorkflowApplicationData extends BaseEntity {

    /**
     * 字段数据主键。
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 所属申请标识。
     */
    private Long applicationId;

    /**
     * 申请业务编码快照。
     */
    private String applicationBusinessId;

    /**
     * 申请标题快照。
     */
    private String applicationTitle;

    /**
     * 父数据节点标识。
     */
    private Long parentId;

    /**
     * 上级字段编码快照。
     */
    private String parentFieldKey;

    /**
     * 上级字段名称快照。
     */
    private String parentFieldLabel;

    /**
     * 数据节点类型。
     */
    private String nodeType;

    /**
     * 当前字段编码。
     */
    private String fieldKey;

    /**
     * 申请内唯一的完整字段路径。
     */
    private String fieldPath;

    /**
     * 字段名称快照。
     */
    private String fieldLabel;

    /**
     * 基础数据类型。
     */
    private String dataType;

    /**
     * 实际业务值。
     */
    private String storageValueJson;

    /**
     * 显示值快照。
     */
    private String displayValueJson;

    /**
     * 同级字段排序。
     */
    private Integer orderNum;

    /**
     * 完整字段定义快照。
     */
    private String fieldConfigJson;

}

