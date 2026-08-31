package com.hk.algorithm.extension;

import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.domain.model.AlgorithmProcessContext;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;

/**
 * 算法业务扩展接口，仅定义业务差异点。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
public interface AlgorithmBusinessExtension {
    /** 获取业务类型。 */
    AlgorithmBusinessType businessType();

    /** 校验业务输入。 */
    default void validate(AlgorithmExecutionContext context) {
    }

    /** 准备算法输入文件。 */
    void prepareInput(AlgorithmExecutionContext context) throws Exception;

    /** 构建进程启动规格。 */
    AlgorithmProcessSpec buildProcess(AlgorithmExecutionContext context);

    /** 解析算法输出。 */
    AlgorithmParseResult parseOutput(AlgorithmExecutionContext context) throws Exception;

    /** 发送业务结果通知。 */
    default void notifyResult(AlgorithmExecutionContext context, AlgorithmParseResult result) {
    }
}
