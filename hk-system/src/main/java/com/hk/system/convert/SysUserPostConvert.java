package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysUserPost;
import com.hk.system.domain.dto.SysUserPostDTO;
import com.hk.system.domain.vo.SysUserPostVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysUserPostConvert {
    SysUserPostDTO toDto(SysUserPost entity);

    List<SysUserPostDTO> toDto(List<SysUserPost> entityList);

    SysUserPost toEntity(SysUserPostDTO dto);

    List<SysUserPost> toEntity(List<SysUserPostDTO> dtoList);

    SysUserPostVO toVo(SysUserPost entity);

    List<SysUserPostVO> toVo(List<SysUserPost> entityList);

    SysUserPost toEntity(SysUserPostVO vo);

    List<SysUserPost> toEntityFromVo(List<SysUserPostVO> voList);

    SysUserPostVO toVo(SysUserPostDTO dto);

    List<SysUserPostVO> toVoFromDto(List<SysUserPostDTO> dtoList);

    SysUserPostDTO toDto(SysUserPostVO vo);

    List<SysUserPostDTO> toDtoFromVo(List<SysUserPostVO> voList);
}
