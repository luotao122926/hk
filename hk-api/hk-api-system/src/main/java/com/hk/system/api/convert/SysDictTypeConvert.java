package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysDictType;
import com.hk.system.api.domain.dto.SysDictTypeDTO;
import com.hk.system.api.domain.vo.SysDictTypeVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysDictTypeConvert {
    SysDictTypeDTO toDto(SysDictType entity);

    List<SysDictTypeDTO> toDto(List<SysDictType> entityList);

    SysDictType toEntity(SysDictTypeDTO dto);

    List<SysDictType> toEntity(List<SysDictTypeDTO> dtoList);

    SysDictTypeVO toVo(SysDictType entity);

    List<SysDictTypeVO> toVo(List<SysDictType> entityList);

    SysDictType toEntity(SysDictTypeVO vo);

    List<SysDictType> toEntityFromVo(List<SysDictTypeVO> voList);

    SysDictTypeVO toVo(SysDictTypeDTO dto);

    List<SysDictTypeVO> toVoFromDto(List<SysDictTypeDTO> dtoList);

    SysDictTypeDTO toDto(SysDictTypeVO vo);

    List<SysDictTypeDTO> toDtoFromVo(List<SysDictTypeVO> voList);
}
