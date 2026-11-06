package com.hk.algorithm.domain.model;

import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;

/**
 * 算法结果解析和上传后的统一处理结果。
 *
 * @param status         最终执行状态
 * @param parseResult    业务结果解析信息
 * @param archiveFileKey 最终结果归档文件标识
 * @author hk
 * @date 2026-09-01 10:00:00
 */
public record AlgorithmResultProcessingResult(AlgorithmExecutionStatus status,
                                              AlgorithmParseResult parseResult,
                                              String archiveFileKey) {
}
