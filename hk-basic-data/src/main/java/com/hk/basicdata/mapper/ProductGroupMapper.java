package com.hk.basicdata.mapper;

import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.dto.ProductGroupDTO;
import com.hk.basicdata.domain.vo.ProductGroupVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 浜у搧缁勪俊鎭暟鎹闂帴鍙ｃ€? *
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
public interface ProductGroupMapper extends BatchMapper<ProductGroup> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ浜у搧缁勫垪琛ㄣ€?     *
     *
     * @param productGroup 鏌ヨ鏉′欢
     * @return 浜у搧缁勪俊鎭垪琛?
     */
    List<ProductGroupVO> selectProductGroupList(ProductGroupDTO query);

    /**
     * 鏍规嵁浜у搧缁勪唬鐮佹煡璇骇鍝佺粍淇℃伅銆?     *
     *
     * @param productGroupCode 浜у搧缁勪唬鐮?     * @return 浜у搧缁勪俊鎭紝涓嶅瓨鍦ㄦ椂杩斿洖绌?
     */
    ProductGroupVO selectByProductGroupCode(String productGroupCode);

    /**
     * 鏌ヨ鍏ㄩ儴鍙€変骇鍝佺粍銆?     *
     *
     * @return 浜у搧缁勪俊鎭垪琛?
     */
    List<ProductGroupVO> selectProductGroupOptions();

    /**
     * 缁熻鎸囧畾浜у搧缁勭粦瀹氱殑鐗╂枡鏁伴噺銆?     *
     *
     * @param ids 浜у搧缁勬爣璇嗛泦鍚?     * @return 缁戝畾鐗╂枡鏁伴噺
     */
    int countItemsByProductGroupIds(@Param("ids") Collection<Long> ids);

    /**
     * 缁熻鎸囧畾浜у搧缁勫叧鑱旂殑瑙勬牸鏁伴噺銆?     *
     *
     * @param ids 浜у搧缁勬爣璇嗛泦鍚?     * @return 浜у搧缁勮鏍兼暟閲?
     */
    int countSpecificationsByProductGroupIds(@Param("ids") Collection<Long> ids);
}
