package com.hk.basicdata.routing.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 工艺路径头主数据，维护路径编码和名称。
 *
 * @author hk
 * @date 2026-11-27 09:00:00
 */
@Getter
@Setter
@TableName("routing")
public class Routing extends BaseEntity {

    /**
     * 工艺路径编码。
     */
    private String routingCode;

    /**
     * 工艺路径名称。
     */
    private String routingName;
}
