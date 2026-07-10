package com.hk.job.convert;

import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.job.domain.SysJob;
import com.hk.job.domain.dto.SysJobDTO;
import com.hk.job.domain.vo.SysJobVO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = BaseMapperStruct.class)
public interface SysJobConvert {
    SysJobDTO toDto(SysJob entity);

    List<SysJobDTO> toDto(List<SysJob> entityList);

    SysJob toEntity(SysJobDTO dto);

    List<SysJob> toEntity(List<SysJobDTO> dtoList);

    SysJobVO toVo(SysJob entity);

    List<SysJobVO> toVo(List<SysJob> entityList);

    SysJob toEntity(SysJobVO vo);

    List<SysJob> toEntityFromVo(List<SysJobVO> voList);

    SysJobVO toVo(SysJobDTO dto);

    List<SysJobVO> toVoFromDto(List<SysJobDTO> dtoList);

    SysJobDTO toDto(SysJobVO vo);

    List<SysJobDTO> toDtoFromVo(List<SysJobVO> voList);
}
