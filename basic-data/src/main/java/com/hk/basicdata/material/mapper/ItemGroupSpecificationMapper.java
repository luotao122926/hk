package com.hk.basicdata.material.mapper;

import com.hk.basicdata.material.domain.ItemGroupSpecification;
import com.hk.basicdata.material.domain.dto.ItemGroupSpecificationDTO;
import com.hk.basicdata.material.domain.vo.ItemGroupSpecificationVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 物料组规格数据访问接口。
 *
 * @author hk
 * @date 2026-11-16 13:00:00
 */
public interface ItemGroupSpecificationMapper extends BatchMapper<ItemGroupSpecification> {

    /**
     * 根据条件查询物料组规格列表。
     *
     * @param query 查询条件
     * @return 物料组规格列表
     */
    List<ItemGroupSpecificationVO> selectItemGroupSpecificationList(
            ItemGroupSpecificationDTO query);

    /**
     * 根据物料组和规格名称查询唯一记录。
     *
     * @param itemGroupId 物料组标识
     * @param specification 规格名称
     * @return 物料组规格记录，不存在时返回空
     */
    ItemGroupSpecificationVO selectByItemFamilyAndSpecification(@Param("itemGroupId") Long itemGroupId,
                                                              @Param("specification") String specification);
}
