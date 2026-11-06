package com.hk.basicdata.planning.mapper;

import com.hk.basicdata.planning.domain.PlanParameter;
import com.hk.basicdata.planning.domain.dto.PlanParameterDTO;
import com.hk.basicdata.planning.domain.vo.PlanParameterVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 计划参数数据库映射接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface PlanParameterMapper extends BatchMapper<PlanParameter> {

    /**
     * 查询计划参数列表，分页由公共上下文处理。
     *
     * @param query 查询条件
     * @return 计划参数列表
     */
    List<PlanParameterVO> selectPlanParameterList(PlanParameterDTO query);
}

