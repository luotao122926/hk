package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysPost;
import com.hk.system.domain.dto.SysPostDTO;
import com.hk.system.domain.vo.SysPostVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysPostConvert {
    SysPostDTO toDto(SysPost entity);

    List<SysPostDTO> toDto(List<SysPost> entityList);

    SysPost toEntity(SysPostDTO dto);

    List<SysPost> toEntity(List<SysPostDTO> dtoList);

    SysPostVO toVo(SysPost entity);

    List<SysPostVO> toVo(List<SysPost> entityList);

    SysPost toEntity(SysPostVO vo);

    List<SysPost> toEntityFromVo(List<SysPostVO> voList);

    SysPostVO toVo(SysPostDTO dto);

    List<SysPostVO> toVoFromDto(List<SysPostDTO> dtoList);

    SysPostDTO toDto(SysPostVO vo);

    List<SysPostDTO> toDtoFromVo(List<SysPostVO> voList);
}
