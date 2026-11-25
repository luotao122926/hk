package com.hk.basicdata.routing.convert;

import com.hk.basicdata.routing.domain.StandardRoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.StandardRoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingResourcePoolVO;
import com.hk.basicdata.routing.domain.excel.StandardRoutingResourcePoolExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 标准工序资源池请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Mapper(config = BaseMapperStruct.class)
public interface StandardRoutingResourcePoolConvert extends BaseConvert<StandardRoutingResourcePool, StandardRoutingResourcePoolDTO, StandardRoutingResourcePoolVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 标准工序资源池实体
     */
    StandardRoutingResourcePool fromExcel(StandardRoutingResourcePoolExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 标准工序资源池实体
     * @return 导出行
     */
    StandardRoutingResourcePoolExcel toExcel(StandardRoutingResourcePool source);
}
