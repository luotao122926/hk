package com.hk.basicdata.resource.convert;

import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.dto.ResourcePoolDTO;
import com.hk.basicdata.resource.domain.vo.ResourcePoolVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 资源池模型转换器。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface ResourcePoolConvert extends BaseConvert<ResourcePool, ResourcePoolDTO, ResourcePoolVO> {
}
