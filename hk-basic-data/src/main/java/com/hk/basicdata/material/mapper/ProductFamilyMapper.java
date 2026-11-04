package com.hk.basicdata.material.mapper;

import com.hk.basicdata.material.domain.ProductFamily;
import com.hk.basicdata.material.domain.dto.ProductFamilyDTO;
import com.hk.basicdata.material.domain.vo.ProductFamilyVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 产品组（大类）数据访问接口。
 *
 * @author hk
 * @date 2026-10-27 14:00:00
 */
public interface ProductFamilyMapper extends BatchMapper<ProductFamily> {

    /**
     * 根据条件查询产品组列表。
     *
     * @param query 查询条件
     * @return 产品组列表
     */
    List<ProductFamilyVO> selectProductFamilyList(ProductFamilyDTO query);

    /**
     * 根据产品组编码查询记录。
     *
     * @param productFamilyCode 产品组编码
     * @return 产品组，不存在时返回空
     */
    ProductFamilyVO selectByProductFamilyCode(String productFamilyCode);

    /**
     * 查询产品组下拉选项。
     *
     * @return 产品组列表
     */
    List<ProductFamilyVO> selectProductFamilyOptions();

    /**
     * 统计关联指定产品组的物料。
     *
     * @param ids 产品组技术标识集合
     * @return 关联物料数量
     */
    int countItemsByProductFamilyIds(@Param("ids") Collection<Long> ids);

    /**
     * 统计关联指定产品组的规格。
     *
     * @param ids 产品组技术标识集合
     * @return 关联规格数量
     */
    int countSpecificationsByProductFamilyIds(@Param("ids") Collection<Long> ids);
}
