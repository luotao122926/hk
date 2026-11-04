package com.hk.system.api.dictionary.domain.vo;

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

    /**
     * 字典类型标识。
     */
    private Long id;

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
