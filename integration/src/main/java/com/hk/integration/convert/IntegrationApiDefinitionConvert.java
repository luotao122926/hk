package com.hk.integration.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.dto.IntegrationApiDefinitionDTO;
import com.hk.integration.domain.vo.IntegrationApiDefinitionVO;
import org.mapstruct.Mapper;

/**
 * 第三方接口定义模型转换器。
 *
 * @author hk
 * @date 2026-08-27 09:38:13
 */
@Mapper(config = BaseMapperStruct.class)
public interface IntegrationApiDefinitionConvert extends
        BaseConvert<IntegrationApiDefinition, IntegrationApiDefinitionDTO, IntegrationApiDefinitionVO> {
}
