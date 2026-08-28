package com.hk.algorithm.mapper;

import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 算法执行配置数据访问接口。
 *
 * @author hk
 * @date 2026-08-28 10:45:00
 */
@Mapper
public interface AlgorithmExecutionConfigMapper extends BatchMapper<AlgorithmExecutionConfig> {
}
