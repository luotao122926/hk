package com.hk.integration.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.integration.domain.IntegrationAuthDefinition;
import com.hk.integration.domain.dto.IntegrationAuthDefinitionDTO;
import com.hk.integration.domain.vo.IntegrationAuthDefinitionVO;
import org.mapstruct.Mapper;

/**
 * 第三方接口鉴权定义模型转换器。
 *
 * @author hk
 * @date 2026-08-27 09:38:13
 */
@Mapper(config = BaseMapperStruct.class)
public interface IntegrationAuthDefinitionConvert extends
        BaseConvert<IntegrationAuthDefinition, IntegrationAuthDefinitionDTO, IntegrationAuthDefinitionVO> {
}
