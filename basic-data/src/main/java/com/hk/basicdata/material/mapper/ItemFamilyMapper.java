package com.hk.basicdata.material.mapper;

import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.domain.dto.ItemFamilyDTO;
import com.hk.basicdata.material.domain.vo.ItemFamilyVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 物料组（大类）数据访问接口。
 *
 * @author hk
 * @date 2026-10-27 14:00:00
 */
public interface ItemFamilyMapper extends BatchMapper<ItemFamily> {

    /**
     * 根据条件查询物料组列表。
     *
     * @param query 查询条件
     * @return 物料组列表
     */
    List<ItemFamilyVO> selectItemFamilyList(ItemFamilyDTO query);

    /**
     * 根据物料组编码查询记录。
     *
     * @param itemFamilyCode 物料组编码
     * @return 物料组，不存在时返回空
     */
    ItemFamilyVO selectByItemFamilyCode(String itemFamilyCode);

    /**
     * 查询物料组下拉选项。
     *
     * @return 物料组列表
     */
    List<ItemFamilyVO> selectItemFamilyOptions();

    /**
     * 统计关联指定物料组的物料。
     *
     * @param ids 物料组技术标识集合
     * @return 关联物料数量
     */
    int countItemsByItemFamilyIds(@Param("ids") Collection<Long> ids);

    /**
     * 统计关联指定物料组的规格。
     *
     * @param ids 物料组技术标识集合
     * @return 关联规格数量
     */
    int countSpecificationsByItemFamilyIds(@Param("ids") Collection<Long> ids);
}
