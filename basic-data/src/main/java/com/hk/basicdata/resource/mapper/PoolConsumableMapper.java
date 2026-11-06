package com.hk.basicdata.resource.mapper;

import com.hk.basicdata.resource.domain.PoolConsumable;
import com.hk.basicdata.resource.domain.dto.PoolConsumableDTO;
import com.hk.basicdata.resource.domain.vo.PoolConsumableVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 资源池耗材消耗数据映射接口。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
public interface PoolConsumableMapper extends BatchMapper<PoolConsumable> {

    /**
     * 查询资源池耗材消耗列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<PoolConsumableVO> selectPoolConsumableList(PoolConsumableDTO query);
}
