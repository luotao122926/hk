package com.hk.algorithm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;

/**
 * 算法执行配置服务接口。
 *
 * @author hk
 * @date 2026-08-28 10:45:00
 */
public interface IAlgorithmExecutionConfigService extends IService<AlgorithmExecutionConfig> {

    /**
     * 根据业务类型和输入类型查询唯一启用配置。
     *
     * @param businessType 算法业务类型
     * @param inputType    算法输入类型
     * @return 启用的算法执行配置
     */
    AlgorithmExecutionConfig getRequired(AlgorithmBusinessType businessType,
                                         AlgorithmInputType inputType);

    /**
     * 根据执行日志查询对应的唯一启用配置。
     *
     * @param execution 算法执行日志
     * @return 启用的算法执行配置
     */
    AlgorithmExecutionConfig getRequired(AlgorithmExecutionLog execution);
}
