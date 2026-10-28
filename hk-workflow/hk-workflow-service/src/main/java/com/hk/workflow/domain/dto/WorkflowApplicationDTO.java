package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流申请查询与内部转换对象。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Getter
@Setter
public class WorkflowApplicationDTO extends BaseDTO {

    /**
     * 申请标识。
     */
    private Long id;

    /**
     * 业务类型编码。
     */
    @Size(max = 64, message = "业务类型不能超过64个字符")
    private String businessType;

    /**
     * 全局业务标识。
     */
    @Size(max = 128, message = "业务标识不能超过128个字符")
    private String businessId;

    /**
     * 申请标题。
     */
    private String title;

    /**
     * 申请人标识。
     */
    private String applicantId;

    /**
     * 提交请求幂等标识。
     */
    private String requestId;

    /**
     * 乐观锁版本。
     */
    private Integer version;

    /**
     * 业务定义标识快照。
     */
    private Long definitionId;

    /**
     * 业务定义编码快照。
     */
    private String definitionCode;

    /**
     * 业务定义名称快照。
     */
    private String definitionName;

}
