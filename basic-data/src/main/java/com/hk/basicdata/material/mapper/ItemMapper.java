package com.hk.basicdata.material.mapper;

import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.domain.dto.ItemDTO;
import com.hk.basicdata.material.domain.vo.ItemVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 物料主数据访问接口。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
public interface ItemMapper extends BatchMapper<Item> {

    /**
     * 根据查询条件查询物料主数据列表。
     *
     * @param query 查询条件
     * @return 物料主数据列表
     */
    List<ItemVO> selectItemList(ItemDTO query);

    /**
     * 根据物料代码查询物料主数据。
     *
     * @param itemCode 物料代码
     * @return 物料主数据，不存在时返回空
     */
    ItemVO selectByItemCode(String itemCode);

    /**
     * 查询全部可选物料。
     *
     * @return 物料主数据列表
     */
    List<ItemVO> selectItemOptions();

    /**
     * 统计指定物料参与的替代关系数量。
     *
     * @param ids 物料标识集合
     * @return 替代关系数量
     */
    int countSubstitutesByItemIds(@Param("ids") Collection<Long> ids);

    /**
     * 统计指定物料关联的规格数量。
     *
     * @param ids 物料标识集合
     * @return 物料规格数量
     */
    int countSpecificationsByItemIds(@Param("ids") Collection<Long> ids);
}
