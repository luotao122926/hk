package com.hk.common.snapshot.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;


/**
 * 公共快照运行参数，保存范围始终由业务注解决定。
 *
 * @author hk
 * @date 2026-11-13 12:56:44
 */
@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "hk.snapshot")
public class SnapshotProperties {

    /**
     * 专用存储工作线程数，应结合数据库连接池容量设置。
     */
    @Min(1)
    @Max(256)
    private int threads = 2;

    /**
     * 等待队列的整体任务数，不等同于记录数或内存容量。
     */
    @Min(1)
    @Max(100000)
    private int queueCapacity = 32;

}
