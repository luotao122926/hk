package com.hk.basicdata.calendar.mapper;

import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftRuleVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 班次规则数据映射接口。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
public interface ShiftRuleMapper extends BatchMapper<ShiftRule> {

    /**
     * 查询班次规则主数据列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<ShiftRuleVO> selectShiftRuleList(ShiftRuleDTO query);
}
