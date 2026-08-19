package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.ProductGroup;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 产品组信息数据访问接口。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
public interface ProductGroupMapper extends BaseMapper<ProductGroup> {

    /**
     * 根据条件查询产品组列表。
     *
     * @param productGroup 查询条件
     * @return 产品组信息列表
     */
    List<ProductGroup> selectProductGroupList(ProductGroup productGroup);

    /**
     * 根据产品组代码查询产品组信息。
     *
     * @param productGroupCode 产品组代码
     * @return 产品组信息，不存在时返回空
     */
    ProductGroup selectByProductGroupCode(String productGroupCode);

    /**
     * 查询全部可选产品组。
     *
     * @return 产品组信息列表
     */
    List<ProductGroup> selectProductGroupOptions();

    /**
     * 统计指定产品组绑定的物料数量。
     *
     * @param ids 产品组标识集合
     * @return 绑定物料数量
     */
    int countItemsByProductGroupIds(@Param("ids") Collection<Long> ids);

    /**
     * 统计指定产品组关联的规格数量。
     *
     * @param ids 产品组标识集合
     * @return 产品组规格数量
     */
    int countSpecificationsByProductGroupIds(@Param("ids") Collection<Long> ids);
}
