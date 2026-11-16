package com.hk.basicdata.api.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

/**
 * 基础数据服务返回的订单行及计划单元快照，不依赖持久化实体。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
@Getter
@Setter
public class SalesOrderApiVO {

    /**
     * 订单行标识。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 订单编码。
     */
    private String orderCode;

    /**
     * 订单行号。
     */
    private String orderLineNo;
    /**
     * 解析后的计划单元技术主键。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long planUnitId;

    /**
     * 物料编码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 计划地点编码。
     */
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    private String planLocationName;
}
