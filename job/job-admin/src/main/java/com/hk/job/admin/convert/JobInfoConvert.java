package com.hk.job.admin.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.job.admin.domain.JobInfo;
import com.hk.job.admin.domain.dto.JobInfoDTO;
import com.hk.job.admin.domain.vo.JobInfoVO;
import org.mapstruct.Mapper;

/**
 * 调度任务对象转换器。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface JobInfoConvert extends BaseConvert<JobInfo, JobInfoDTO, JobInfoVO> {
}
