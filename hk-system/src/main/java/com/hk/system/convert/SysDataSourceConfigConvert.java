package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysDataSourceConfig;
import com.hk.system.domain.dto.SysDataSourceConfigDTO;
import com.hk.system.domain.vo.SysDataSourceConfigVO;
import org.mapstruct.Mapper;

/**
 * 业务数据源配置模型转换器。
 *
 * @author hk
 * @date 2026-08-14 00:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface SysDataSourceConfigConvert
        extends BaseConvert<SysDataSourceConfig, SysDataSourceConfigDTO, SysDataSourceConfigVO> {
}
