package com.hk.basicdata.api.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 物料主数据远程响应对象。
 *
 * @author hk
 * @date 2026-08-27 13:00:00
 */
@Getter
@Setter
public class ItemVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 物料标识。
     */
    private Long id;

    /**
     * 物料代码。
     */
    private String materialCode;

    /**
     * 物料名称。
     */
    private String materialName;

    /**
     * 产品组标识。
     */
    private Long productGroupId;

    /**
     * 产品组代码。
     */
    private String productGroupCode;

    /**
     * 产品组名称。
     */
    private String productGroupName;

    /**
     * 是否具有制造属性。
     */
    private String manufacturingEnabled;

    /**
     * 是否具有采购属性。
     */
    private String purchasingEnabled;

    /**
     * 物料类别。
     */
    private String materialCategory;

    /**
     * 计量单位。
     */
    private String unit;

    /**
     * 物料等级。
     */
    private Integer grade;

    /**
     * 包装类型。
     */
    private String packagingType;

    /**
     * 制造周期。
     */
    private Integer manufacturingCycle;

    /**
     * 采购周期。
     */
    private Integer purchasingCycle;

    /**
     * 是否为关键物料。
     */
    private String keyMaterial;

    /**
     * 是否启用自定义规格。
     */
    private String customSpecEnabled;

    /**
     * 物料优先级。
     */
    private Integer priority;

    /**
     * 有效期开始时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validStartTime;

    /**
     * 有效期结束时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validEndTime;

    /**
     * 启用状态。
     */
    private String status;
}
