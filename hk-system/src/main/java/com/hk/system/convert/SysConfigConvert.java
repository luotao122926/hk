package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysConfig;
import com.hk.system.domain.dto.SysConfigDTO;
import com.hk.system.domain.vo.SysConfigVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysConfigConvert {

    SysConfigDTO toDto(SysConfig entity);

    List<SysConfigDTO> toDto(List<SysConfig> entityList);

    SysConfig toEntity(SysConfigDTO dto);

    List<SysConfig> toEntity(List<SysConfigDTO> dtoList);

    SysConfigVO toVo(SysConfig entity);

    List<SysConfigVO> toVo(List<SysConfig> entityList);

    SysConfig toEntity(SysConfigVO vo);

    List<SysConfig> toEntityFromVo(List<SysConfigVO> voList);
}
