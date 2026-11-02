package com.hk.basicdata.api.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料主数据远程查询对象。
 *
 * @author hk
 * @date 2026-08-27 13:00:00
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
     * 物料类别。
     */
    private String materialCategory;

    /**
     * 是否具有制造属性。
     */
    private String manufacturingEnabled;

    /**
     * 是否具有采购属性。
     */
    private String purchasingEnabled;
}
