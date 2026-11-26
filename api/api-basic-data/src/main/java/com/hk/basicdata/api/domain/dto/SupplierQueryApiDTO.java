package com.hk.basicdata.api.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 批量读取供应商来源快照的远程请求。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
@Getter
@Setter
public class SupplierQueryApiDTO extends BaseDTO {

    /**
     * 供应商技术主键集合，每批最多500项。
     */
    @Size(max = 500, message = "每批最多查询500个厂家")
    private List<@NotNull @Positive Long> ids;

    /**
     * 供应商编码集合，用于导入时批量定位所有组织下的同码供应商。
     */
    @Size(max = 500, message = "每批最多查询500个厂家编码")
    private List<@NotBlank @Size(max = 20) String> supplierCodes;

    /**
     * 禁止空请求扩展为全量供应商查询。
     *
     * @return 是否提供至少一组查询键
     */
    @JsonIgnore
    @AssertTrue(message = "厂家标识集合或厂家编码集合不能为空")
    public boolean isSelectionProvided() {
        return ids != null && !ids.isEmpty() || supplierCodes != null && !supplierCodes.isEmpty();
    }
}
