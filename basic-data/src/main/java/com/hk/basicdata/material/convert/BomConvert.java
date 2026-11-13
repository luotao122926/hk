package com.hk.basicdata.material.convert;

import com.hk.basicdata.material.domain.Bom;
import com.hk.basicdata.material.domain.dto.BomDTO;
import com.hk.basicdata.material.domain.vo.BomVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
