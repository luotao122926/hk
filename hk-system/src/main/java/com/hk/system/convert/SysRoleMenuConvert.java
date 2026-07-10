package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysRoleMenu;
import com.hk.system.domain.dto.SysRoleMenuDTO;
import com.hk.system.domain.vo.SysRoleMenuVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysRoleMenuConvert {
    SysRoleMenuDTO toDto(SysRoleMenu entity);

    List<SysRoleMenuDTO> toDto(List<SysRoleMenu> entityList);

    SysRoleMenu toEntity(SysRoleMenuDTO dto);

    List<SysRoleMenu> toEntity(List<SysRoleMenuDTO> dtoList);

    SysRoleMenuVO toVo(SysRoleMenu entity);

    List<SysRoleMenuVO> toVo(List<SysRoleMenu> entityList);

    SysRoleMenu toEntity(SysRoleMenuVO vo);

    List<SysRoleMenu> toEntityFromVo(List<SysRoleMenuVO> voList);

    SysRoleMenuVO toVo(SysRoleMenuDTO dto);

    List<SysRoleMenuVO> toVoFromDto(List<SysRoleMenuDTO> dtoList);

    SysRoleMenuDTO toDto(SysRoleMenuVO vo);

    List<SysRoleMenuDTO> toDtoFromVo(List<SysRoleMenuVO> voList);
}
