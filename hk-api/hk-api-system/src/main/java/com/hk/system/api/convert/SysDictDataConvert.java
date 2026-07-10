package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysDictData;
import com.hk.system.api.domain.dto.SysDictDataDTO;
import com.hk.system.api.domain.vo.SysDictDataVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysDictDataConvert {
    SysDictDataDTO toDto(SysDictData entity);

    List<SysDictDataDTO> toDto(List<SysDictData> entityList);

    SysDictData toEntity(SysDictDataDTO dto);

    List<SysDictData> toEntity(List<SysDictDataDTO> dtoList);

    SysDictDataVO toVo(SysDictData entity);

    List<SysDictDataVO> toVo(List<SysDictData> entityList);

    SysDictData toEntity(SysDictDataVO vo);

    List<SysDictData> toEntityFromVo(List<SysDictDataVO> voList);

    SysDictDataVO toVo(SysDictDataDTO dto);

    List<SysDictDataVO> toVoFromDto(List<SysDictDataDTO> dtoList);

    SysDictDataDTO toDto(SysDictDataVO vo);

    List<SysDictDataDTO> toDtoFromVo(List<SysDictDataVO> voList);
}
