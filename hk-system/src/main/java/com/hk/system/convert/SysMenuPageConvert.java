package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysMenuPage;
import com.hk.system.domain.vo.SysMenuPageVO;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysMenuPageConvert {
    SysMenuPageVO toVo(SysMenuPage entity);

    List<SysMenuPageVO> toVo(List<SysMenuPage> entities);
}
