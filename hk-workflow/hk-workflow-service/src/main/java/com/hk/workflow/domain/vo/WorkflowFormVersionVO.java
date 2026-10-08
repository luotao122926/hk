package com.hk.workflow.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流表单版本响应对象。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Getter
@Setter
public class WorkflowFormVersionVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 表单版本标识，按字符串返回以避免浏览器丢失雪花标识精度。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 所属流程定义标识。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long definitionId;

    /**
     * 所属流程定义的业务类型编码。
     */
    private String businessType;

    /**
     * 所属流程定义编码。
     */
    private String definitionCode;

    /**
     * 所属流程定义名称。
     */
    private String definitionName;

    /**
     * 所属流程定义的扩展服务。
     */
    private String extensionService;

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
