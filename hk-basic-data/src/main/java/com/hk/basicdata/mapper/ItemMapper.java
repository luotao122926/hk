package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.basicdata.domain.Item;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 鐗╂枡涓绘暟鎹闂帴鍙ｃ€? *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
public interface ItemMapper extends BatchMapper<Item> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ鐗╂枡涓绘暟鎹垪琛ㄣ€?     *
     * @param item 鏌ヨ鏉′欢
     * @return 鐗╂枡涓绘暟鎹垪琛?     */
    List<Item> selectItemList(Item item);

    /**
     * 鏍规嵁鐗╂枡浠ｇ爜鏌ヨ鐗╂枡涓绘暟鎹€?     *
     * @param materialCode 鐗╂枡浠ｇ爜
     * @return 鐗╂枡涓绘暟鎹紝涓嶅瓨鍦ㄦ椂杩斿洖绌?     */
    Item selectByMaterialCode(String materialCode);

    /**
     * 鏌ヨ鍏ㄩ儴鍙€夌墿鏂欍€?     *
     * @return 鐗╂枡涓绘暟鎹垪琛?     */
    List<Item> selectItemOptions();

    /**
     * 缁熻鎸囧畾鐗╂枡鍙備笌鐨勬浛浠ｅ叧绯绘暟閲忋€?     *
     * @param ids 鐗╂枡鏍囪瘑闆嗗悎
     * @return 鏇夸唬鍏崇郴鏁伴噺
     */
    int countSubstitutesByItemIds(@Param("ids") Collection<Long> ids);

    /**
     * 缁熻鎸囧畾鐗╂枡鍏宠仈鐨勮鏍兼暟閲忋€?     *
     * @param ids 鐗╂枡鏍囪瘑闆嗗悎
     * @return 鐗╂枡瑙勬牸鏁伴噺
     */
    int countSpecificationsByItemIds(@Param("ids") Collection<Long> ids);
}
