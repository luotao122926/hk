package com.hk.job.admin.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 执行器注册信息查询数据传输对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobRegistryDTO extends BaseQueryDTO {

    /**
     * 注册超时时间，单位为秒。
     */
    private Integer timeout;

    /**
     * 查询基准时间。
     */
    private Date nowTime;
}
