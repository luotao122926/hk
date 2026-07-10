package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysRoleDept;
import com.hk.system.domain.dto.SysRoleDeptDTO;
import com.hk.system.domain.vo.SysRoleDeptVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysRoleDeptConvert {
    SysRoleDeptDTO toDto(SysRoleDept entity);

    List<SysRoleDeptDTO> toDto(List<SysRoleDept> entityList);

    SysRoleDept toEntity(SysRoleDeptDTO dto);

    List<SysRoleDept> toEntity(List<SysRoleDeptDTO> dtoList);

    SysRoleDeptVO toVo(SysRoleDept entity);

    List<SysRoleDeptVO> toVo(List<SysRoleDept> entityList);

    SysRoleDept toEntity(SysRoleDeptVO vo);

    List<SysRoleDept> toEntityFromVo(List<SysRoleDeptVO> voList);

    SysRoleDeptVO toVo(SysRoleDeptDTO dto);

    List<SysRoleDeptVO> toVoFromDto(List<SysRoleDeptDTO> dtoList);

    SysRoleDeptDTO toDto(SysRoleDeptVO vo);

    List<SysRoleDeptDTO> toDtoFromVo(List<SysRoleDeptVO> voList);
}
