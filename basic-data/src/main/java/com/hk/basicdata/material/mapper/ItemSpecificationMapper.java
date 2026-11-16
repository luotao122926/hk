package com.hk.basicdata.material.mapper;

import com.hk.basicdata.material.domain.ItemSpecification;
import com.hk.basicdata.material.domain.dto.ItemSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ItemSpecificationVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 鐗╂枡瑙勬牸鏁版嵁璁块棶鎺ュ彛銆? *
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
public interface ItemSpecificationMapper extends BatchMapper<ItemSpecification> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ鐗╂枡瑙勬牸鍒楄〃銆?     *
     *
     * @param query 查询条件
     * @return 鐗╂枡瑙勬牸鍒楄〃
     */
    List<ItemSpecificationVO> selectItemSpecificationList(ItemSpecificationDTO query);

    /**
     * 鏍规嵁鐗╂枡鍜岃鏍兼煡璇㈠敮涓€璁板綍銆?     *
     *
     * @param itemId        鐗╂枡鏍囪瘑
     * @param specification 瑙勬牸鍚嶇О
     * @return 鐗╂枡瑙勬牸璁板綍锛屼笉瀛樺湪鏃惰繑鍥炵┖
     */
    ItemSpecificationVO selectByItemAndSpecification(@Param("itemId") Long itemId,
                                                     @Param("specification") String specification);
}
