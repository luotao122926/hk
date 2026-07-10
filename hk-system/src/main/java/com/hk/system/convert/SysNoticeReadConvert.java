package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysNoticeRead;
import com.hk.system.domain.dto.SysNoticeReadDTO;
import com.hk.system.domain.vo.SysNoticeReadVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysNoticeReadConvert {
    SysNoticeReadDTO toDto(SysNoticeRead entity);

    List<SysNoticeReadDTO> toDto(List<SysNoticeRead> entityList);

    SysNoticeRead toEntity(SysNoticeReadDTO dto);

    List<SysNoticeRead> toEntity(List<SysNoticeReadDTO> dtoList);

    SysNoticeReadVO toVo(SysNoticeRead entity);

    List<SysNoticeReadVO> toVo(List<SysNoticeRead> entityList);

    SysNoticeRead toEntity(SysNoticeReadVO vo);

    List<SysNoticeRead> toEntityFromVo(List<SysNoticeReadVO> voList);

    SysNoticeReadVO toVo(SysNoticeReadDTO dto);

    List<SysNoticeReadVO> toVoFromDto(List<SysNoticeReadDTO> dtoList);

    SysNoticeReadDTO toDto(SysNoticeReadVO vo);

    List<SysNoticeReadDTO> toDtoFromVo(List<SysNoticeReadVO> voList);
}
