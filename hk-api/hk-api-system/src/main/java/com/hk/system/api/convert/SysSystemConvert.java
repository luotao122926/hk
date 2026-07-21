package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.api.domain.vo.SysSystemVO;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysSystemConvert {
    SysSystemVO toVo(SysSystem entity);
    List<SysSystemVO> toVo(List<SysSystem> entities);
}
