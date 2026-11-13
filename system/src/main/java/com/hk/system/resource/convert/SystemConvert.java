package com.hk.system.resource.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.api.resource.domain.dto.SystemDTO;
import com.hk.system.api.resource.domain.vo.SystemVO;
import com.hk.system.resource.domain.System;
import org.mapstruct.Mapper;

/**
 * 系统实体、数据传输对象和视图对象转换器。
 *
 * @author hk
 * @date 2026-08-25 16:10:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface SystemConvert extends BaseConvert<System, SystemDTO, SystemVO> {
}
