package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysUserRole;
import com.hk.system.domain.dto.SysUserRoleDTO;
import com.hk.system.domain.vo.SysUserRoleVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysUserRoleConvert {
    SysUserRoleDTO toDto(SysUserRole entity);

    List<SysUserRoleDTO> toDto(List<SysUserRole> entityList);

    SysUserRole toEntity(SysUserRoleDTO dto);

    List<SysUserRole> toEntity(List<SysUserRoleDTO> dtoList);

    SysUserRoleVO toVo(SysUserRole entity);

    List<SysUserRoleVO> toVo(List<SysUserRole> entityList);

    SysUserRole toEntity(SysUserRoleVO vo);

    List<SysUserRole> toEntityFromVo(List<SysUserRoleVO> voList);

    SysUserRoleVO toVo(SysUserRoleDTO dto);

    List<SysUserRoleVO> toVoFromDto(List<SysUserRoleDTO> dtoList);

    SysUserRoleDTO toDto(SysUserRoleVO vo);

    List<SysUserRoleDTO> toDtoFromVo(List<SysUserRoleVO> voList);
}
