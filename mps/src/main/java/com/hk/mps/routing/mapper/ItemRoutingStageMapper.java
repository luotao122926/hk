package com.hk.mps.routing.mapper;

import com.hk.mps.routing.domain.ItemRoutingStage;
import com.hk.mps.routing.domain.dto.ItemRoutingStageDTO;
import com.hk.mps.routing.domain.vo.ItemRoutingStageVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 物料工艺路线主数据访问接口。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
public interface ItemRoutingStageMapper extends BatchMapper<ItemRoutingStage> {

    /**
     * 按条件查询物料工艺路线。
     *
     * @param query 查询条件
     * @return 物料工艺路线响应列表
     */
    List<ItemRoutingStageVO> selectItemRoutingStageList(ItemRoutingStageDTO query);

    /**
     * 按物料编码、工艺路线版本和工艺段编码精确查找记录。
     *
     * @param query 物料编码、路线版本及工艺段编码
     * @return 匹配物料工艺路线，不存在时为空
     */
    ItemRoutingStageVO selectByBusinessKey(ItemRoutingStageDTO query);
}
