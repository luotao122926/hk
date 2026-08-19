package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.Item;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 物料主数据访问接口。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
public interface ItemMapper extends BaseMapper<Item> {

    /**
     * 根据条件查询物料主数据列表。
     *
     * @param item 查询条件
     * @return 物料主数据列表
     */
    List<Item> selectItemList(Item item);

    /**
     * 根据物料代码查询物料主数据。
     *
     * @param materialCode 物料代码
     * @return 物料主数据，不存在时返回空
     */
    Item selectByMaterialCode(String materialCode);

    /**
     * 查询全部可选物料。
     *
     * @return 物料主数据列表
     */
    List<Item> selectItemOptions();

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
