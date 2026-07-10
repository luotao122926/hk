package com.hk.system.api.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.SysOperLog;
import com.hk.system.api.domain.dto.SysOperLogDTO;
import com.hk.system.api.domain.vo.SysOperLogVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysOperLogConvert {
    SysOperLogDTO toDto(SysOperLog entity);

    List<SysOperLogDTO> toDto(List<SysOperLog> entityList);

    SysOperLog toEntity(SysOperLogDTO dto);

    List<SysOperLog> toEntity(List<SysOperLogDTO> dtoList);

    SysOperLogVO toVo(SysOperLog entity);

    List<SysOperLogVO> toVo(List<SysOperLog> entityList);

    SysOperLog toEntity(SysOperLogVO vo);

    List<SysOperLog> toEntityFromVo(List<SysOperLogVO> voList);

    SysOperLogVO toVo(SysOperLogDTO dto);

    List<SysOperLogVO> toVoFromDto(List<SysOperLogDTO> dtoList);

    SysOperLogDTO toDto(SysOperLogVO vo);

    List<SysOperLogDTO> toDtoFromVo(List<SysOperLogVO> voList);
}
