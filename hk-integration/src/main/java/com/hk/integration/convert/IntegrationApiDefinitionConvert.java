package com.hk.integration.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.integration.model.IntegrationApiDefinition;
import com.hk.integration.model.dto.IntegrationApiDefinitionDTO;
import com.hk.integration.model.vo.IntegrationApiDefinitionVO;
import org.mapstruct.Mapper;

/**
 * 第三方接口定义实体与请求数据对象转换器。
 *
 * @author hk
 * @date 2026-08-17 16:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface IntegrationApiDefinitionConvert extends
        BaseConvert<IntegrationApiDefinition, IntegrationApiDefinitionDTO, IntegrationApiDefinitionVO> {
}
