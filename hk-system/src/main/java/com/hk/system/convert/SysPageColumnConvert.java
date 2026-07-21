package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysPageColumn;
import com.hk.system.domain.vo.SysPageColumnVO;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysPageColumnConvert {
    SysPageColumnVO toVo(SysPageColumn entity);

    List<SysPageColumnVO> toVo(List<SysPageColumn> entities);
}
