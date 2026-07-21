package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysBtn;
import com.hk.system.domain.vo.SysBtnVO;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysBtnConvert {
    SysBtnVO toVo(SysBtn entity);
    List<SysBtnVO> toVo(List<SysBtn> entities);
}
