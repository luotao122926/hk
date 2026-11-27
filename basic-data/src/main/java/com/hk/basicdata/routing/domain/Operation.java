package com.hk.basicdata.routing.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 工序主数据，维护工序编码和名称。
 *
 * @author hk
 * @date 2026-11-27 11:15:00
 */
@Getter
@Setter
@TableName("operation")
public class Operation extends BaseEntity {

    /**
     * 工序编码。
     */
    private String operationCode;

    /**
     * 工序名称。
     */
    private String operationName;

    /**
     * 工序序号，可空，填写时必须为正整数。
     */
    private Integer seqNo;
}
