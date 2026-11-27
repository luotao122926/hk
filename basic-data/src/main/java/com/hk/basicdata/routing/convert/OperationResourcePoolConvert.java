package com.hk.basicdata.routing.convert;

import com.hk.basicdata.routing.domain.OperationResourcePool;
import com.hk.basicdata.routing.domain.dto.OperationResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.OperationResourcePoolVO;
import com.hk.basicdata.routing.domain.excel.OperationResourcePoolExcel;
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
public interface OperationResourcePoolConvert extends BaseConvert<OperationResourcePool, OperationResourcePoolDTO, OperationResourcePoolVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 工序资源池实体
     */
    OperationResourcePool fromExcel(OperationResourcePoolExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 工序资源池实体
     * @return 导出行
     */
    OperationResourcePoolExcel toExcel(OperationResourcePool source);
}
