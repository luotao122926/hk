package com.hk.algorithm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.algorithm.domain.AlgorithmBusinessProcessLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 算法业务解析日志数据访问接口。
 *
 * @author hk
 * @date 2026-07-27 17:40:00
 */
@Mapper
public interface AlgorithmBusinessProcessLogMapper extends BaseMapper<AlgorithmBusinessProcessLog> {
}
