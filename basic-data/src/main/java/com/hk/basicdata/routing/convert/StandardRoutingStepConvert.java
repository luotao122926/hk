package com.hk.basicdata.routing.convert;

import com.hk.basicdata.routing.domain.StandardRoutingStep;
import com.hk.basicdata.routing.domain.dto.StandardRoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingStepVO;
import com.hk.basicdata.routing.domain.excel.StandardRoutingStepExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 标准工艺路径请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@Mapper(config = BaseMapperStruct.class)
public interface StandardRoutingStepConvert extends BaseConvert<StandardRoutingStep, StandardRoutingStepDTO, StandardRoutingStepVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 标准工艺路径实体
     */
    StandardRoutingStep fromExcel(StandardRoutingStepExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 标准工艺路径实体
     * @return 导出行
     */
    StandardRoutingStepExcel toExcel(StandardRoutingStep source);
}
