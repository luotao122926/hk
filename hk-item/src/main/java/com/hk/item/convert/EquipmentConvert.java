package com.hk.item.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.item.domain.Equipment;
import com.hk.item.domain.dto.EquipmentDTO;
import com.hk.item.domain.vo.EquipmentVO;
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
