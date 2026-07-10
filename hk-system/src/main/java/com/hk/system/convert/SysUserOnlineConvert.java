package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysUserOnline;
import com.hk.system.domain.dto.SysUserOnlineDTO;
import com.hk.system.domain.vo.SysUserOnlineVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysUserOnlineConvert {
    SysUserOnlineDTO toDto(SysUserOnline entity);

    List<SysUserOnlineDTO> toDto(List<SysUserOnline> entityList);

    SysUserOnline toEntity(SysUserOnlineDTO dto);

    List<SysUserOnline> toEntity(List<SysUserOnlineDTO> dtoList);

    SysUserOnlineVO toVo(SysUserOnline entity);

    List<SysUserOnlineVO> toVo(List<SysUserOnline> entityList);

    SysUserOnline toEntity(SysUserOnlineVO vo);

    List<SysUserOnline> toEntityFromVo(List<SysUserOnlineVO> voList);

    SysUserOnlineVO toVo(SysUserOnlineDTO dto);

    List<SysUserOnlineVO> toVoFromDto(List<SysUserOnlineDTO> dtoList);

    SysUserOnlineDTO toDto(SysUserOnlineVO vo);

    List<SysUserOnlineDTO> toDtoFromVo(List<SysUserOnlineVO> voList);
}
