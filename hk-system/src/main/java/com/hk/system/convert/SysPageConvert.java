package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysPage;
import com.hk.system.domain.vo.SysPageVO;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysPageConvert {
    SysPageVO toVo(SysPage entity);
    List<SysPageVO> toVo(List<SysPage> entities);
}
