package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.ItemSubstitute;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物料替代料关系数据访问接口。
 *
 * @author hk
 * @date 2026-08-18 17:18:38
 */
public interface ItemSubstituteMapper extends BaseMapper<ItemSubstitute> {

    /**
     * 根据条件查询物料替代料关系列表。
     *
     * @param itemSubstitute 查询条件
     * @return 物料替代料关系列表
     */
    List<ItemSubstitute> selectItemSubstituteList(ItemSubstitute itemSubstitute);

    /**
     * 根据原物料、替代料和生效时间查询替代关系。
     *
     * @param itemId 原物料标识
     * @param substituteItemId 替代料标识
     * @param effectiveTime 生效时间
     * @return 替代关系，不存在时返回空
     */
    ItemSubstitute selectByRelation(@Param("itemId") Long itemId,
                                    @Param("substituteItemId") Long substituteItemId,
                                    @Param("effectiveTime") LocalDateTime effectiveTime);
}
