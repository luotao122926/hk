package com.hk.system.datasource.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.datasource.domain.DataSourceConfig;
import com.hk.system.datasource.domain.dto.DataSourceConfigDTO;
import com.hk.system.datasource.domain.vo.DataSourceConfigVO;
import org.mapstruct.Mapper;

/**
 * 业务数据源配置模型转换器。
 *
 * @author hk
 * @date 2026-08-14 00:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface DataSourceConfigConvert
        extends BaseConvert<DataSourceConfig, DataSourceConfigDTO, DataSourceConfigVO> {
}
