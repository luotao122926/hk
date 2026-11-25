package com.hk.basicdata.routing.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 标准工序主数据，不存储标准工序耗时。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@Getter
@Setter
@TableName("standard_routing")
public class StandardRouting extends BaseEntity {

    /**
     * 标准工序编码。
     */
    private String standardRoutingCode;

    /**
     * 标准工序名称。
     */
    private String standardRoutingName;
}
