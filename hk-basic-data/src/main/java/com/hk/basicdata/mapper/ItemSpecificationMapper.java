package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.ItemSpecification;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 物料规格数据访问接口。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
public interface ItemSpecificationMapper extends BaseMapper<ItemSpecification> {

    /**
     * 根据条件查询物料规格列表。
     *
     * @param itemSpecification 查询条件
     * @return 物料规格列表
     */
    List<ItemSpecification> selectItemSpecificationList(ItemSpecification itemSpecification);

    /**
     * 根据物料和规格查询唯一记录。
     *
     * @param itemId 物料标识
     * @param specification 规格名称
     * @return 物料规格记录，不存在时返回空
     */
    ItemSpecification selectByItemAndSpecification(@Param("itemId") Long itemId,
                                                    @Param("specification") String specification);
}
