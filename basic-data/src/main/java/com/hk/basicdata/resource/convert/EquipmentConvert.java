package com.hk.basicdata.resource.convert;

import com.hk.basicdata.resource.domain.Equipment;
import com.hk.basicdata.resource.domain.dto.EquipmentDTO;
import com.hk.basicdata.resource.domain.vo.EquipmentVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
