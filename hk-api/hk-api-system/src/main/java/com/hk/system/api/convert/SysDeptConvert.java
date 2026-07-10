package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysDept;
import com.hk.system.api.domain.dto.SysDeptDTO;
import com.hk.system.api.domain.vo.SysDeptVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysDeptConvert {
    SysDeptDTO toDto(SysDept entity);

    List<SysDeptDTO> toDto(List<SysDept> entityList);

    SysDept toEntity(SysDeptDTO dto);

    List<SysDept> toEntity(List<SysDeptDTO> dtoList);

    SysDeptVO toVo(SysDept entity);

    List<SysDeptVO> toVo(List<SysDept> entityList);

    SysDept toEntity(SysDeptVO vo);

    List<SysDept> toEntityFromVo(List<SysDeptVO> voList);

    SysDeptVO toVo(SysDeptDTO dto);

    List<SysDeptVO> toVoFromDto(List<SysDeptDTO> dtoList);

    SysDeptDTO toDto(SysDeptVO vo);

    List<SysDeptDTO> toDtoFromVo(List<SysDeptVO> voList);
}
