package com.hk.basicdata.planning.mapper;

import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.dto.PlanLocationDTO;
import com.hk.basicdata.planning.domain.vo.PlanLocationVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 计划地点持久化接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
public interface PlanLocationMapper extends BatchMapper<PlanLocation> {

    /**
     * 查询计划地点列表。
     *
     * @param query 查询条件
     * @return 计划地点列表
     */
    List<PlanLocationVO> selectPlanLocationList(PlanLocationDTO query);
}

