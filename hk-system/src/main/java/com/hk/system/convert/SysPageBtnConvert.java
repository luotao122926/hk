package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysPageBtn;
import com.hk.system.domain.vo.SysPageBtnVO;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperStruct.class)
public interface SysPageBtnConvert {
    SysPageBtnVO toVo(SysPageBtn entity);

    List<SysPageBtnVO> toVo(List<SysPageBtn> entities);
}
