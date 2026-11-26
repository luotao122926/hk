package com.hk.mps.outsourcing.convert;

import com.hk.mps.outsourcing.domain.OutsourcingCapacity;
import com.hk.mps.outsourcing.domain.dto.OutsourcingCapacityDTO;
import com.hk.mps.outsourcing.domain.vo.OutsourcingCapacityVO;
import com.hk.mps.outsourcing.domain.excel.OutsourcingCapacityExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 外协产能请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface OutsourcingCapacityConvert extends BaseConvert<OutsourcingCapacity, OutsourcingCapacityDTO, OutsourcingCapacityVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 外协产能实体
     */
    OutsourcingCapacity fromExcel(OutsourcingCapacityExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 外协产能实体
     * @return 导出行
     */
    OutsourcingCapacityExcel toExcel(OutsourcingCapacity source);
}
