package com.hk.basicdata.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.dto.CustomerDTO;
import com.hk.basicdata.domain.vo.CustomerVO;
import org.mapstruct.Mapper;

/**
 * 客户信息模型转换器。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface CustomerConvert extends BaseConvert<Customer, CustomerDTO, CustomerVO> {
}
