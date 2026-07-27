package com.hk.algorithm.service;

import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.mapper.AlgorithmExecutionSlotMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 算法执行分布式容量槽初始化器。
 *
 * @author hk
 * @date 2026-07-27 18:10:00
 */
@Component
public class AlgorithmExecutionSlotInitializer implements ApplicationRunner {
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;
    /**
     * 算法执行容量槽数据访问接口。
     */
    private final AlgorithmExecutionSlotMapper slotMapper;

    /**
     * 创建算法执行分布式容量槽初始化器。
     *
     * @param properties 算法执行配置
     * @param slotMapper 算法执行容量槽数据访问接口
     */
    public AlgorithmExecutionSlotInitializer(AlgorithmExecutionProperties properties,
                                             AlgorithmExecutionSlotMapper slotMapper) {
        this.properties = properties;
        this.slotMapper = slotMapper;
    }

    /**
     * 初始化配置数量的分布式容量槽。
     *
     * @param args 应用启动参数
     */
    @Override
    public void run(ApplicationArguments args) {
        for (int slotNo = 1; slotNo <= properties.getMaxConcurrent(); slotNo++) {
            slotMapper.ensureSlot(slotNo);
        }
    }
}
