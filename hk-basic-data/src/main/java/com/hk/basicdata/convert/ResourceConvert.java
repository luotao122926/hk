package com.hk.basicdata.convert;

import com.hk.basicdata.domain.Resource;
import com.hk.basicdata.domain.dto.ResourceDTO;
import com.hk.basicdata.domain.vo.ResourceVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 资源模型转换器。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ResourceConvert extends BaseConvert<Resource, ResourceDTO, ResourceVO> {
}
