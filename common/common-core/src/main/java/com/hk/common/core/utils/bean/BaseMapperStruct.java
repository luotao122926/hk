package com.hk.common.core.utils.bean;

import org.mapstruct.MapperConfig;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct 基础配置。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@MapperConfig(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BaseMapperStruct {
}
