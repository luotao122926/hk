package com.hk.basicdata.convert;

import com.hk.basicdata.domain.Bom;
import com.hk.basicdata.domain.dto.BomDTO;
import com.hk.basicdata.domain.vo.BomVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 标准BOM数据模型转换器。
 *
 * @author hk
 * @date 2026-08-26 16:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface BomConvert extends BaseConvert<Bom, BomDTO, BomVO> {
}
