package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysMenu;
import com.hk.system.domain.dto.SysMenuDTO;
import com.hk.system.domain.vo.SysMenuVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysMenuConvert {
    SysMenuDTO toDto(SysMenu entity);

    List<SysMenuDTO> toDto(List<SysMenu> entityList);

    SysMenu toEntity(SysMenuDTO dto);

    List<SysMenu> toEntity(List<SysMenuDTO> dtoList);

    SysMenuVO toVo(SysMenu entity);

    List<SysMenuVO> toVo(List<SysMenu> entityList);

    SysMenu toEntity(SysMenuVO vo);

    List<SysMenu> toEntityFromVo(List<SysMenuVO> voList);

    SysMenuVO toVo(SysMenuDTO dto);

    List<SysMenuVO> toVoFromDto(List<SysMenuDTO> dtoList);

    SysMenuDTO toDto(SysMenuVO vo);

    List<SysMenuDTO> toDtoFromVo(List<SysMenuVO> voList);
}
