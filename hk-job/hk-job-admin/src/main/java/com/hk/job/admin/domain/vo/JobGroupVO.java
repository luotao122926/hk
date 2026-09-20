package com.hk.job.admin.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.utils.StringUtils;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 执行器组视图对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobGroupVO {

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
    private Integer addressType;

    /**
     * 执行器地址列表。
     */
    private String addressList;

    /**
     * 执行器访问令牌。
     */
    private String accessToken;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 解析后的执行器地址集合。
     */
    private List<String> registryList;

    /**
     * 获取解析后的执行器地址集合。
     *
     * @return 执行器地址集合
     */
    public List<String> getRegistryList() {
        if (StringUtils.isNotBlank(addressList)) {
            registryList = StringUtils.str2List(addressList, ",");
        }
        return registryList;
    }
}
