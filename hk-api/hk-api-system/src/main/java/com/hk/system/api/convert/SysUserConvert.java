package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysUser;
import com.hk.system.api.domain.dto.SysUserDTO;
import com.hk.system.api.domain.vo.SysUserVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysUserConvert {
    SysUserDTO toDto(SysUser entity);

    List<SysUserDTO> toDto(List<SysUser> entityList);

    SysUser toEntity(SysUserDTO dto);

    List<SysUser> toEntity(List<SysUserDTO> dtoList);

    SysUserVO toVo(SysUser entity);

    List<SysUserVO> toVo(List<SysUser> entityList);

    SysUser toEntity(SysUserVO vo);

    List<SysUser> toEntityFromVo(List<SysUserVO> voList);

    SysUserVO toVo(SysUserDTO dto);

    List<SysUserVO> toVoFromDto(List<SysUserDTO> dtoList);

    SysUserDTO toDto(SysUserVO vo);

    List<SysUserDTO> toDtoFromVo(List<SysUserVO> voList);
}
