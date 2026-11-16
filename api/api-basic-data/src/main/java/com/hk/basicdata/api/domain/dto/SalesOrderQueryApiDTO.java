package com.hk.basicdata.api.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 执行侧批量读取订单行关联的查询条件。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
@Getter
@Setter
public class SalesOrderQueryApiDTO extends BaseQueryDTO {

    /**
     * 订单编码集合。
     */
    private List<String> orderCodeList;

    @Override
    public void setSkipDataPermission(boolean skipDataPermission) {
        super.setSkipDataPermission(true);
    }
}
