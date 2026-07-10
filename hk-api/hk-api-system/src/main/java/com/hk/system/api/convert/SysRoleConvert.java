package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysRole;
import com.hk.system.api.domain.dto.SysRoleDTO;
import com.hk.system.api.domain.vo.SysRoleVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysRoleConvert {
    SysRoleDTO toDto(SysRole entity);

    List<SysRoleDTO> toDto(List<SysRole> entityList);

    SysRole toEntity(SysRoleDTO dto);

    List<SysRole> toEntity(List<SysRoleDTO> dtoList);

    SysRoleVO toVo(SysRole entity);

    List<SysRoleVO> toVo(List<SysRole> entityList);

    SysRole toEntity(SysRoleVO vo);

    List<SysRole> toEntityFromVo(List<SysRoleVO> voList);

    SysRoleVO toVo(SysRoleDTO dto);

    List<SysRoleVO> toVoFromDto(List<SysRoleDTO> dtoList);

    SysRoleDTO toDto(SysRoleVO vo);

    List<SysRoleDTO> toDtoFromVo(List<SysRoleVO> voList);
}
