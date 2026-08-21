package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.basicdata.domain.ItemSubstitute;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 鐗╂枡鏇夸唬鏂欏叧绯绘暟鎹闂帴鍙ｃ€? *
 * @author hk
 * @date 2026-08-18 17:18:38
 */
public interface ItemSubstituteMapper extends BatchMapper<ItemSubstitute> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ鐗╂枡鏇夸唬鏂欏叧绯诲垪琛ㄣ€?     *
     * @param itemSubstitute 鏌ヨ鏉′欢
     * @return 鐗╂枡鏇夸唬鏂欏叧绯诲垪琛?     */
    List<ItemSubstitute> selectItemSubstituteList(ItemSubstitute itemSubstitute);

    /**
     * 鏍规嵁鍘熺墿鏂欍€佹浛浠ｆ枡鍜岀敓鏁堟椂闂存煡璇㈡浛浠ｅ叧绯汇€?     *
     * @param itemId           鍘熺墿鏂欐爣璇?     * @param substituteItemId 鏇夸唬鏂欐爣璇?     * @param effectiveTime    鐢熸晥鏃堕棿
     * @return 鏇夸唬鍏崇郴锛屼笉瀛樺湪鏃惰繑鍥炵┖
     */
    ItemSubstitute selectByRelation(@Param("itemId") Long itemId,
                                    @Param("substituteItemId") Long substituteItemId,
                                    @Param("effectiveTime") LocalDateTime effectiveTime);
}
