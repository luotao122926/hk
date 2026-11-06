package com.hk.basicdata.resource.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 消耗矩阵视图对象。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Getter
@Setter
public class PoolItemMatrixVO extends BaseVO {

    /**
     * 记录标识。
     */
    private Long id;

    /**
     * 资源池标识。
     */
    private Long poolId;

    /**
     * 资源池编码。
     */
    private String poolCode;

    /**
     * 资源池名称。
     */
    private String poolName;

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料编码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 单件标准工时。
     */
    private BigDecimal stdHoursPerUnit;

    /**
     * 准备时间。
     */
    private BigDecimal setupTime;

    /**
     * 良率。
     */
    private BigDecimal yieldRate;

    /**
     * 换型成本。
     */
    private BigDecimal changeoverCost;

    /**
     * 启停状态。
     */
    private String status;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

}
