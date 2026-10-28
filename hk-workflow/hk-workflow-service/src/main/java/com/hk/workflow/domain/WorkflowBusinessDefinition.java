package com.hk.workflow.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流业务定义实体。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Getter
@Setter
@TableName("wf_business_definition")
public class WorkflowBusinessDefinition extends BaseEntity {

    /**
     * 流程定义标识。
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 全局稳定业务类型编码。
     */
    private String businessType;

    /**
     * 稳定流程定义编码。
     */
    private String definitionCode;

    /**
     * 流程定义名称。
     */
    private String definitionName;

    /**
     * 发起流程入口图标，支持内置编码、自定义字符或图片地址。
     */
    private String icon;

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
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

    /**
     * 乐观锁版本。
     */
    @Version
    private Integer version;
}
