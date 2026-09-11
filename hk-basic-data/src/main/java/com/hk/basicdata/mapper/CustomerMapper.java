package com.hk.basicdata.mapper;

import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.dto.CustomerDTO;
import com.hk.basicdata.domain.vo.CustomerVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 瀹㈡埛淇℃伅鏁版嵁璁块棶鎺ュ彛銆? *
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
public interface CustomerMapper extends BatchMapper<Customer> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ瀹㈡埛鍒楄〃銆?     *
     *
     * @param customer 鏌ヨ鏉′欢
     * @return 瀹㈡埛淇℃伅鍒楄〃
     */
    List<CustomerVO> selectCustomerList(CustomerDTO query);

    /**
     * 鏍规嵁瀹㈡埛缂栫爜鏌ヨ瀹㈡埛淇℃伅銆?     *
     *
     * @param customerCode 瀹㈡埛缂栫爜
     * @return 瀹㈡埛淇℃伅锛屼笉瀛樺湪鏃惰繑鍥炵┖
     */
    CustomerVO selectByCustomerCode(String customerCode);
}
