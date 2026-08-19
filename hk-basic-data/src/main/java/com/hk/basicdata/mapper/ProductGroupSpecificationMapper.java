package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.ProductGroupSpecification;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 产品组规格数据访问接口。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
public interface ProductGroupSpecificationMapper extends BaseMapper<ProductGroupSpecification> {

    /**
     * 根据条件查询产品组规格列表。
     *
     * @param productGroupSpecification 查询条件
     * @return 产品组规格列表
     */
    List<ProductGroupSpecification> selectProductGroupSpecificationList(
            ProductGroupSpecification productGroupSpecification);

    /**
     * 根据产品组和规格查询唯一记录。
     *
     * @param productGroupId 产品组标识
     * @param specification 规格名称
     * @return 产品组规格记录，不存在时返回空
     */
    ProductGroupSpecification selectByProductGroupAndSpecification(@Param("productGroupId") Long productGroupId,
                                                                    @Param("specification") String specification);
}
