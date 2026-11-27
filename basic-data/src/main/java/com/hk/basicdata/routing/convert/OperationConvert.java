package com.hk.basicdata.routing.convert;

import com.hk.basicdata.routing.domain.Operation;
import com.hk.basicdata.routing.domain.dto.OperationDTO;
import com.hk.basicdata.routing.domain.vo.OperationVO;
import com.hk.basicdata.routing.domain.excel.OperationExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 工序请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-27 11:15:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface OperationConvert extends BaseConvert<Operation, OperationDTO, OperationVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 工序实体
     */
    Operation fromExcel(OperationExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 工序实体
     * @return 导出行
     */
    OperationExcel toExcel(Operation source);
}
