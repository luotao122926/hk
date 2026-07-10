package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysNotice;
import com.hk.system.domain.dto.SysNoticeDTO;
import com.hk.system.domain.vo.SysNoticeVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysNoticeConvert {
    SysNoticeDTO toDto(SysNotice entity);

    List<SysNoticeDTO> toDto(List<SysNotice> entityList);

    SysNotice toEntity(SysNoticeDTO dto);

    List<SysNotice> toEntity(List<SysNoticeDTO> dtoList);

    SysNoticeVO toVo(SysNotice entity);

    List<SysNoticeVO> toVo(List<SysNotice> entityList);

    SysNotice toEntity(SysNoticeVO vo);

    List<SysNotice> toEntityFromVo(List<SysNoticeVO> voList);

    SysNoticeVO toVo(SysNoticeDTO dto);

    List<SysNoticeVO> toVoFromDto(List<SysNoticeDTO> dtoList);

    SysNoticeDTO toDto(SysNoticeVO vo);

    List<SysNoticeDTO> toDtoFromVo(List<SysNoticeVO> voList);
}
