package com.hk.mps.routing.convert;

import com.hk.mps.routing.domain.ItemRoutingStage;
import com.hk.mps.routing.domain.dto.ItemRoutingStageDTO;
import com.hk.mps.routing.domain.vo.ItemRoutingStageVO;
import com.hk.mps.routing.domain.excel.ItemRoutingStageExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 物料工艺路线请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ItemRoutingStageConvert extends BaseConvert<ItemRoutingStage, ItemRoutingStageDTO, ItemRoutingStageVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 物料工艺路线实体
     */
    ItemRoutingStage fromExcel(ItemRoutingStageExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 物料工艺路线实体
     * @return 导出行
     */
    ItemRoutingStageExcel toExcel(ItemRoutingStage source);
}
