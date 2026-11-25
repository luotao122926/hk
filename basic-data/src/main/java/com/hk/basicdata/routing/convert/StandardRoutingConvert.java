package com.hk.basicdata.routing.convert;

import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.routing.domain.dto.StandardRoutingDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingVO;
import com.hk.basicdata.routing.domain.excel.StandardRoutingExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 标准工序请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface StandardRoutingConvert extends BaseConvert<StandardRouting, StandardRoutingDTO, StandardRoutingVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 标准工序实体
     */
    StandardRouting fromExcel(StandardRoutingExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 标准工序实体
     * @return 导出行
     */
    StandardRoutingExcel toExcel(StandardRouting source);
}
