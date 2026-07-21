package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysColumn;
import com.hk.system.domain.vo.SysColumnVO;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysColumnConvert {
    SysColumnVO toVo(SysColumn entity);
    List<SysColumnVO> toVo(List<SysColumn> entities);
}
