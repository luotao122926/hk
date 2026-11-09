package com.hk.common.core.web.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 数据传输对象基类。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
@Setter
@Getter
public class BaseDTO {

    /**
     * 业务状态
     */
    private String status;

    /**
     * 备注信息
     */
    private String remark;

}
