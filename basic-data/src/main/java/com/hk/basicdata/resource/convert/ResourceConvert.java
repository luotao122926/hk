package com.hk.basicdata.resource.convert;

import com.hk.basicdata.resource.domain.Resource;
import com.hk.basicdata.resource.domain.dto.ResourceDTO;
import com.hk.basicdata.resource.domain.vo.ResourceVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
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
