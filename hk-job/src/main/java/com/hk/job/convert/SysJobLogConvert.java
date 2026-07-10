package com.hk.job.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.job.domain.SysJobLog;
import com.hk.job.domain.dto.SysJobLogDTO;
import com.hk.job.domain.vo.SysJobLogVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysJobLogConvert {
    SysJobLogDTO toDto(SysJobLog entity);

    List<SysJobLogDTO> toDto(List<SysJobLog> entityList);

    SysJobLog toEntity(SysJobLogDTO dto);

    List<SysJobLog> toEntity(List<SysJobLogDTO> dtoList);

    SysJobLogVO toVo(SysJobLog entity);

    List<SysJobLogVO> toVo(List<SysJobLog> entityList);

    SysJobLog toEntity(SysJobLogVO vo);

    List<SysJobLog> toEntityFromVo(List<SysJobLogVO> voList);

    SysJobLogVO toVo(SysJobLogDTO dto);

    List<SysJobLogVO> toVoFromDto(List<SysJobLogDTO> dtoList);

    SysJobLogDTO toDto(SysJobLogVO vo);

    List<SysJobLogDTO> toDtoFromVo(List<SysJobLogVO> voList);
}
