package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 字典类型视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class DictTypeVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    /**
     * 字典类型标识。
     */
    private Long dictId;

    /**
     * 字典名称。
     */
    private String dictName;

    /**
     * 字典类型。
     */
    private String dictType;

    /**
     * 字典状态。
     */
    private String status;
}
