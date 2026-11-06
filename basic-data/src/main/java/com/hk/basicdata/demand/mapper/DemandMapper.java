package com.hk.basicdata.demand.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.basicdata.demand.domain.Demand;
import com.hk.basicdata.demand.domain.dto.DemandDTO;
import com.hk.basicdata.demand.domain.vo.DemandVO;

import java.util.List;

/**
 * 其他需求持久化接口。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
public interface DemandMapper extends BatchMapper<Demand> {

    /**
     * 按条件查询其他需求。
     *
     * @param query 查询条件
     * @return 完整业务数据
     */
    List<DemandVO> selectDemandList(DemandDTO query);
}
