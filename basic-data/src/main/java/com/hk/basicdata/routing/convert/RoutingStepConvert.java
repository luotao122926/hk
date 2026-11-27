package com.hk.basicdata.routing.convert;

import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.RoutingStepVO;
import com.hk.basicdata.routing.domain.excel.RoutingStepExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 工艺路径步骤请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-27 10:20:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface RoutingStepConvert extends BaseConvert<RoutingStep, RoutingStepDTO, RoutingStepVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 工艺路径步骤实体
     */
    RoutingStep fromExcel(RoutingStepExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 工艺路径步骤实体
     * @return 导出行
     */
    RoutingStepExcel toExcel(RoutingStep source);
}
