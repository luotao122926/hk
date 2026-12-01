package com.hk.basicdata.customer.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.basicdata.customer.domain.Customer;
import com.hk.basicdata.customer.domain.dto.CustomerDTO;
import com.hk.basicdata.customer.domain.vo.CustomerVO;
import com.hk.basicdata.customer.domain.excel.CustomerExcel;
import org.mapstruct.Mapper;

/**
 * 客户信息模型转换器。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface CustomerConvert extends BaseConvert<Customer, CustomerDTO, CustomerVO> {
    /**
     * 将客户导入行转换为持久化数据。
     *
     * @param source 客户导入行
     * @return 客户持久化数据
     */
    Customer fromExcel(CustomerExcel source);

    /**
     * 将客户持久化数据转换为导出行。
     *
     * @param source 客户持久化数据
     * @return 客户导出行
     */
    CustomerExcel toExcel(Customer source);
}
