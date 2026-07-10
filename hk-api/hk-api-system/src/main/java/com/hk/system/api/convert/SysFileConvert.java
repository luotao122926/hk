package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysFile;
import com.hk.system.api.domain.dto.SysFileDTO;
import com.hk.system.api.domain.vo.SysFileVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysFileConvert {
    SysFileDTO toDto(SysFile entity);

    List<SysFileDTO> toDto(List<SysFile> entityList);

    SysFile toEntity(SysFileDTO dto);

    List<SysFile> toEntity(List<SysFileDTO> dtoList);

    SysFileVO toVo(SysFile entity);

    List<SysFileVO> toVo(List<SysFile> entityList);

    SysFile toEntity(SysFileVO vo);

    List<SysFile> toEntityFromVo(List<SysFileVO> voList);

    SysFileVO toVo(SysFileDTO dto);

    List<SysFileVO> toVoFromDto(List<SysFileDTO> dtoList);

    SysFileDTO toDto(SysFileVO vo);

    List<SysFileDTO> toDtoFromVo(List<SysFileVO> voList);
}
