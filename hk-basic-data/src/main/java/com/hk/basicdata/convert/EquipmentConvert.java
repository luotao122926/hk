package com.hk.basicdata.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.basicdata.domain.Equipment;
import com.hk.basicdata.domain.dto.EquipmentDTO;
import com.hk.basicdata.domain.vo.EquipmentVO;
import org.mapstruct.Mapper;

/**
 * 设备信息模型转换器。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface EquipmentConvert extends BaseConvert<Equipment, EquipmentDTO, EquipmentVO> {
}
