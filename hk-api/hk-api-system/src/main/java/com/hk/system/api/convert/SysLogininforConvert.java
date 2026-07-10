package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysLogininfor;
import com.hk.system.api.domain.dto.SysLogininforDTO;
import com.hk.system.api.domain.vo.SysLogininforVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysLogininforConvert {
    SysLogininforDTO toDto(SysLogininfor entity);

    List<SysLogininforDTO> toDto(List<SysLogininfor> entityList);

    SysLogininfor toEntity(SysLogininforDTO dto);

    List<SysLogininfor> toEntity(List<SysLogininforDTO> dtoList);

    SysLogininforVO toVo(SysLogininfor entity);

    List<SysLogininforVO> toVo(List<SysLogininfor> entityList);

    SysLogininfor toEntity(SysLogininforVO vo);

    List<SysLogininfor> toEntityFromVo(List<SysLogininforVO> voList);

    SysLogininforVO toVo(SysLogininforDTO dto);

    List<SysLogininforVO> toVoFromDto(List<SysLogininforDTO> dtoList);

    SysLogininforDTO toDto(SysLogininforVO vo);

    List<SysLogininforDTO> toDtoFromVo(List<SysLogininforVO> voList);
}
