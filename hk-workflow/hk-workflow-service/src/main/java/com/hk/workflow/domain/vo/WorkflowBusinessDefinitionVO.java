package com.hk.workflow.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流业务定义响应对象。
 *
 * @author hk
 * @date 2026-10-08 10:26:17
 */
@Getter
@Setter
public class WorkflowBusinessDefinitionVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;
    /**
     * 业务类型记录标识。
     */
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
     * 当前发布表单版本号。
     */
    private Integer currentFormVersionNo;
    /**
     * 当前发布表单版本状态。
     */
    private String currentFormVersionStatus;
    /**
     * 当前发布流程版本标识。
     */
    private Long currentProcessVersionId;
    /**
     * 当前发布流程版本号。
     */
    private Integer currentProcessVersionNo;
    /**
     * 当前发布流程版本状态。
     */
    private String currentProcessVersionStatus;
    /**
     * 业务扩展服务名称。
     */
    private String extensionService;
    /**
     * 用作申请标题的表单字段键。
     */
    private String titleField;
    /**
     * 启用状态。
     */
    private String status;
    /**
     * 乐观锁版本。
     */
    private Integer version;
}
