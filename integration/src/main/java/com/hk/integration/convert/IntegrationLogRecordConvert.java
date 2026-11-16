package com.hk.integration.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.integration.domain.IntegrationLogRecord;
import com.hk.integration.domain.dto.IntegrationLogRecordDTO;
import com.hk.integration.domain.vo.IntegrationLogRecordVO;
import org.mapstruct.Mapper;

/**
 * 第三方接口访问日志模型转换器。
 *
 * @author hk
 * @date 2026-08-27 09:38:13
 */
@Mapper(config = BaseMapperStruct.class)
public interface IntegrationLogRecordConvert extends
        BaseConvert<IntegrationLogRecord, IntegrationLogRecordDTO, IntegrationLogRecordVO> {
}
