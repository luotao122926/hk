package com.hk.basicdata.routing.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 工序主数据，不存储工序耗时。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@Getter
@Setter
@TableName("routing")
public class Routing extends BaseEntity {

    /**
     * 工序编码。
     */
    private String routingCode;

    /**
     * 工序名称。
     */
    private String routingName;
}
