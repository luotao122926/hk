package com.hk.job.admin.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.domain.dto.JobGroupDTO;
import com.hk.job.admin.domain.vo.JobGroupVO;
import org.mapstruct.Mapper;

/**
 * 执行器组对象转换器。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface JobGroupConvert extends BaseConvert<JobGroup, JobGroupDTO, JobGroupVO> {
}
