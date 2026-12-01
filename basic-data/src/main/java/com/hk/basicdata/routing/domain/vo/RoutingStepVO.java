package com.hk.basicdata.routing.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 工艺路径步骤查询响应。
 *
 * @author hk
 * @date 2026-11-27 10:20:00
 */
@Getter
@Setter
public class RoutingStepVO extends BaseVO {

    /**
     * 默认主键。
     */
    private Long id;

    /**
     * 工艺路径主键，引用routing.id。
     */
    private Long routingId;

    /**
     * 工艺路径编码快照。
     */
    private String routingCode;

    /**
     * 工艺路径名称快照。
     */
    private String routingName;

    /**
     * 工序主键，引用operation.id。
     */
    private Long operationId;

    /**
     * 工序编码快照。
     */
    private String operationCode;

    /**
     * 工序名称快照。
     */
    private String operationName;

    /**
     * 路径内顺序号，范围为1至9999。
     */
    private Integer seqNo;

    /**
     * 喷砂层数。
     */
    private Integer sandblastingNumber;

    /**
     * 喷砂时间（分钟）。
     */
    private Integer sandblastingTime;

    /**
     * 干燥时间（小时）。
     */
    private Integer dryTime;

    /**
     * 统一启停状态。
     */
    private String status;

    /**
     * 当前步骤对应的唯一工序详情，不存在或无权限时为空。
     */
    private OperationVO operation;
}
