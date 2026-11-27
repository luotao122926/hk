package com.hk.basicdata.routing.convert;

import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.dto.RoutingDTO;
import com.hk.basicdata.routing.domain.vo.RoutingVO;
import com.hk.basicdata.routing.domain.excel.RoutingExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 工艺路径请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-27 09:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface RoutingConvert extends BaseConvert<Routing, RoutingDTO, RoutingVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 工艺路径实体
     */
    Routing fromExcel(RoutingExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 工艺路径实体
     * @return 导出行
     */
    RoutingExcel toExcel(Routing source);
}
