package com.hk.basicdata.planning.mapper;

import com.hk.basicdata.planning.domain.PlanUnit;
import com.hk.basicdata.planning.domain.dto.PlanUnitDTO;
import com.hk.basicdata.planning.domain.vo.PlanUnitVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 计划单元数据库映射接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface PlanUnitMapper extends BatchMapper<PlanUnit> {

    /**
     * 查询计划单元列表，分页由公共上下文处理。
     *
     * @param query 查询条件
     * @return 计划单元列表
     */
    List<PlanUnitVO> selectPlanUnitList(PlanUnitDTO query);
}

