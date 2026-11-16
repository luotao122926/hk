package com.hk.basicdata.routing.convert;

import com.hk.basicdata.routing.domain.RoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.RoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.RoutingResourcePoolVO;
import com.hk.basicdata.routing.domain.excel.RoutingResourcePoolExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 工序资源池请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Mapper(config = BaseMapperStruct.class)
public interface RoutingResourcePoolConvert extends BaseConvert<RoutingResourcePool, RoutingResourcePoolDTO, RoutingResourcePoolVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 工序资源池实体
     */
    RoutingResourcePool fromExcel(RoutingResourcePoolExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 工序资源池实体
     * @return 导出行
     */
    RoutingResourcePoolExcel toExcel(RoutingResourcePool source);
}
