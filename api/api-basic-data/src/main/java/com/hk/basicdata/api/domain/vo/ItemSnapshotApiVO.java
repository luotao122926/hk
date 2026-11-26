package com.hk.basicdata.api.domain.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 物料关联使用的技术主键、编码及名称快照。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
@Getter
@Setter
public class ItemSnapshotApiVO {

    /**
     * 物料默认技术主键。
     */
    private Long id;

    /**
     * 物料编码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;
}
