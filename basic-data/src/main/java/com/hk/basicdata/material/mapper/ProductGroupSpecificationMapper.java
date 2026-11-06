package com.hk.basicdata.material.mapper;

import com.hk.basicdata.material.domain.ProductGroupSpecification;
import com.hk.basicdata.material.domain.dto.ProductGroupSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ProductGroupSpecificationVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 浜у搧缁勮鏍兼暟鎹闂帴鍙ｃ€? *
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
public interface ProductGroupSpecificationMapper extends BatchMapper<ProductGroupSpecification> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ浜у搧缁勮鏍煎垪琛ㄣ€?     *
     *
     * @param query 查询条件
     * @return 浜у搧缁勮鏍煎垪琛?
     */
    List<ProductGroupSpecificationVO> selectProductGroupSpecificationList(
            ProductGroupSpecificationDTO query);

    /**
     * 鏍规嵁浜у搧缁勫拰瑙勬牸鏌ヨ鍞竴璁板綍銆?     *
     *
     * @param productGroupId 浜у搧缁勬爣璇?     * @param specification  瑙勬牸鍚嶇О
     * @return 浜у搧缁勮鏍艰褰曪紝涓嶅瓨鍦ㄦ椂杩斿洖绌?
     */
    ProductGroupSpecificationVO selectByProductFamilyAndSpecification(@Param("productGroupId") Long productGroupId,
                                                                      @Param("specification") String specification);
}
