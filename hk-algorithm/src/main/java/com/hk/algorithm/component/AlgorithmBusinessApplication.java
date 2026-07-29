package com.hk.algorithm.component;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.model.AlgorithmSubmitResult;

/**
 * 单个业务类型的算法提交和终止入口。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public interface AlgorithmBusinessApplication extends AlgorithmBusinessComponent {

    /**
     * 提交新的算法执行任务。
     *
     * @param businessData 业务请求数据
     * @return 算法提交结果
     */
    AlgorithmSubmitResult submit(JsonNode businessData);

    /**
     * 请求终止指定算法执行任务。
     *
     * @param executionId 执行日志主键
     * @return 是否成功修改执行状态
     */
    boolean terminate(Long executionId);
}
