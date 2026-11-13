package com.hk.job.admin.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.job.admin.domain.JobLogGlue;
import com.hk.job.admin.domain.dto.JobLogGlueDTO;
import com.hk.job.admin.domain.vo.JobLogGlueVO;
import org.mapstruct.Mapper;

/**
 * 任务 GLUE 变更日志对象转换器。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface JobLogGlueConvert extends BaseConvert<JobLogGlue, JobLogGlueDTO, JobLogGlueVO> {
}
