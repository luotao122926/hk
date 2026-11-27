package com.hk.basicdata.material.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 物料的直接父件BOM列表和完整下级BOM结构。
 *
 * @author hk
 * @date 2026-11-27 12:58:11
 */
@Getter
@Setter
public class BomStructureVO extends BaseVO {

    /**
     * 当前查询的物料编码。
     */
    private String materialCode;

    /**
     * 本次指定的版本，未指定时为空并按各子件实际版本分别返回。
     */
    private String version;

    /**
     * 当前物料的子件BOM结构，通过节点自身的 children 继续嵌套全部层级，叶子节点无 children。
     */
    private List<BomVO> bomList = List.of();

    /**
     * 直接引用当前物料的父件BOM关系，只保留一层，不继续向上展开。
     */
    private List<BomVO> parentBomList = List.of();
}
