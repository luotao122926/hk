package com.hk.workflow.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流业务定义实体。
 *
 * @author hk
 * @date 2026-10-08 10:26:17
 */
@Getter
@Setter
@TableName("wf_business_definition")
public class WorkflowBusinessDefinition extends BaseEntity {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 业务类型记录标识。
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 全局稳定业务类型编码。
     */
    private String businessType;
    /**
     * 业务类型展示名称。
     */
    private String businessName;
    /**
     * 稳定表单编码。
     */
    private String formCode;
    /**
     * 表单展示名称。
     */
    private String formName;
    /**
     * 稳定流程编码。
     */
    private String processCode;
    /**
     * 流程展示名称。
     */
    private String processName;
    /**
     * 当前发布表单版本标识。
     */
    private Long currentFormVersionId;
    /**
     * 当前发布流程版本标识。
     */
    private Long currentProcessVersionId;
    /**
     * 业务扩展服务名称。
     */
    private String extensionService;
    /**
     * 用作申请标题的表单字段键。
     */
    private String titleField;
    /**
     * 启用状态，零表示启用，一表示停用。
     */
    private String status;
    /**
     * 乐观锁版本。
     */
    @Version
    private Integer version;
}
