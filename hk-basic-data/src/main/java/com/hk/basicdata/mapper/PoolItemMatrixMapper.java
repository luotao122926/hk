package com.hk.basicdata.mapper;

import com.hk.basicdata.domain.PoolItemMatrix;
import com.hk.basicdata.domain.dto.PoolItemMatrixDTO;
import com.hk.basicdata.domain.vo.PoolItemMatrixVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 消耗矩阵数据映射接口。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
public interface PoolItemMatrixMapper extends BatchMapper<PoolItemMatrix> {

    /**
     * 查询消耗矩阵列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<PoolItemMatrixVO> selectPoolItemMatrixList(PoolItemMatrixDTO query);
}
