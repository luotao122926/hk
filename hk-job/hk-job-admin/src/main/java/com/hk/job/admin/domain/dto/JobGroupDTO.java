package com.hk.job.admin.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 执行器组请求数据传输对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobGroupDTO extends BaseDTO {

    /**
     * 执行器组标识。
     */
    private Integer id;

    /**
     * 执行器应用名称。
     */
    private String appname;

    /**
     * 执行器名称。
     */
    private String name;

    /**
     * 执行器地址类型。
     */
    private Integer addressType = 0;

    /**
     * 执行器地址列表。
     */
    private String addressList;

    /**
     * 执行器访问令牌。
     */
    private String accessToken;

    /**
     * 查询偏移量。
     */
    private Integer offset = 0;

    /**
     * 查询条数。
     */
    private Integer pagesize = 10;
}
