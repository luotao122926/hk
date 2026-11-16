package com.hk.basicdata.supplier.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.basicdata.supplier.enums.SupplierType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 供应商请求及查询对象。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
@Getter
@Setter
public class SupplierDTO extends BaseQueryDTO {

    /**
     * 供应商唯一编码。
     */
    @NotBlank(message = "供应商唯一编码不能为空")
    @Size(max = 20, message = "供应商唯一编码长度超出限制")
    private String supplierCode;

    /**
     * 供应商名称。
     */
    @NotBlank(message = "供应商名称不能为空")
    @Size(max = 50, message = "供应商名称长度超出限制")
    private String supplierName;

    /**
     * 供应商类别。
     */
    @EnumValue(value = SupplierType.class, useCode = true, message = "供应商类别只能为原材料、外协或贸易")
    private String supplierType;

    /**
     * 供应商等级，仅作为管理属性。
     */
    @Size(max = 10, message = "供应商等级不能超过10个字符")
    private String supplierGrade;

    /**
     * 所属组织标识，可空。
     */
    private Long orgId;

    /**
     * 所属组织编码快照，可空。
     */
    @Size(max = 20, message = "组织编码不能超过20个字符")
    private String orgCode;

    /**
     * 所属组织名称快照，可空。
     */
    @Size(max = 100, message = "组织名称不能超过100个字符")
    private String orgName;

    /**
     * 校验继承的数据状态，导入和接口保存使用相同枚举约束。
     *
     * @return 数据状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "数据状态只能为0或1")
    public String getStatus() {
        return super.getStatus();
    }

}
