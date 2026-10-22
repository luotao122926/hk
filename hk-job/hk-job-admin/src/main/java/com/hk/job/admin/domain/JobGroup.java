package com.hk.job.admin.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.utils.StringUtils;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 执行器组实体。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
@TableName("job_group")
public class JobGroup {

    /**
     * 执行器组标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 执行器应用名称。
     */
    @TableField("app_name")
    private String appname;

    /**
     * 执行器名称。
     */
    private String name;

    /**
     * 执行器地址类型，0 表示自动注册，1 表示手动录入。
     */
    private int addressType;

    /**
     * 执行器地址列表，多个地址使用逗号分隔。
     */
    private String addressList;

    /**
     * 执行器访问令牌。
     */
    private String accessToken;

    /**
     * 更新时间。
     */
    private Date updateTime;

    /**
     * 解析后的执行器地址集合。
     */
    @TableField(exist = false)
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
