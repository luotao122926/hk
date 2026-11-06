package com.hk.job.admin.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 执行器注册信息视图对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobRegistryVO {

    /**
     * 注册信息标识。
     */
    private Long id;

    /**
     * 注册分组。
     */
    private String registryGroup;

    /**
     * 注册键。
     */
    private String registryKey;

    /**
     * 注册值。
     */
    private String registryValue;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
