package com.hk.workflow.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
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
     * 乐观锁版本。
     */
    @Version
    private Integer version;
    /**
     * 获取业务状态，并按当前业务规则校验。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
