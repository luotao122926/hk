package com.hk.basicdata.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 物料主数据请求对象。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
@Getter
@Setter
public class ItemDTO extends BaseDTO {

    /**
     * 物料标识。
     */
    private Long id;

    /**
     * 物料代码。
     */
    @NotBlank(message = "物料代码不能为空")
    @Size(max = 64, message = "物料代码不能超过64个字符")
    private String materialCode;

    /**
     * 物料名称。
     */
    @NotBlank(message = "物料名称不能为空")
    @Size(max = 100, message = "物料名称不能超过100个字符")
    private String materialName;

    /**
     * 产品组标识。
     */
    @NotNull(message = "产品组不能为空")
    private Long productGroupId;

    /**
     * 产品组代码。
     */
    @Size(max = 64, message = "产品组代码不能超过64个字符")
    private String productGroupCode;

    /**
     * 产品组名称。
     */
    @Size(max = 100, message = "产品组名称不能超过100个字符")
    private String productGroupName;

    /**
     * 是否具有制造属性，0表示否，1表示是。
     */
    @NotBlank(message = "制造属性不能为空")
    @Pattern(regexp = "[01]", message = "制造属性取值不正确")
    private String manufacturingEnabled;

    /**
     * 是否具有采购属性，0表示否，1表示是。
     */
    @NotBlank(message = "采购属性不能为空")
    @Pattern(regexp = "[01]", message = "采购属性取值不正确")
    private String purchasingEnabled;

    /**
     * 物料类别。
     */
    @NotBlank(message = "物料类别不能为空")
    @Pattern(regexp = "FINISHED|SEMI_FINISHED|RAW_MATERIAL", message = "物料类别取值不正确")
    private String materialCategory;

    /**
     * 计量单位。
     */
    @NotBlank(message = "计量单位不能为空")
    @Size(max = 32, message = "计量单位不能超过32个字符")
    private String unit;

    /**
     * 物料等级。
     */
    @NotNull(message = "物料等级不能为空")
    @Min(value = 0, message = "物料等级不能小于0")
    private Integer grade;

    /**
     * 包装类型。
     */
    @NotBlank(message = "包装类型不能为空")
    @Size(max = 64, message = "包装类型不能超过64个字符")
    private String packagingType;

    /**
     * 制造周期。
     */
    @NotNull(message = "制造周期不能为空")
    @Min(value = 0, message = "制造周期不能小于0")
    private Integer manufacturingCycle;

    /**
     * 采购周期。
     */
    @NotNull(message = "采购周期不能为空")
    @Min(value = 0, message = "采购周期不能小于0")
    private Integer purchasingCycle;

    /**
     * 是否为关键物料，0表示否，1表示是。
     */
    @NotBlank(message = "是否关键物料不能为空")
    @Pattern(regexp = "[01]", message = "是否关键物料取值不正确")
    private String keyMaterial;

    /**
     * 是否启用自定义规格，0表示否，1表示是。
     */
    @NotBlank(message = "是否启用自定义规格不能为空")
    @Pattern(regexp = "[01]", message = "是否启用自定义规格取值不正确")
    private String customSpecEnabled;

    /**
     * 物料优先级，数值越小优先级越高。
     */
    @Min(value = 0, message = "优先级不能小于0")
    private Integer priority;

    /**
     * 有效期开始时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validStartTime;

    /**
     * 有效期开始时间范围开始值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validStartTimeStart;

    /**
     * 有效期开始时间范围结束值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validStartTimeEnd;

    /**
     * 有效期结束时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validEndTime;

    /**
     * 有效期结束时间范围开始值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validEndTimeStart;

    /**
     * 有效期结束时间范围结束值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validEndTimeEnd;
}
