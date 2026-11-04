package com.hk.basicdata.calendar.mapper;

import com.hk.basicdata.calendar.domain.HolidayRule;
import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.calendar.domain.vo.HolidayRuleVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 假日规则数据映射接口。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
public interface HolidayRuleMapper extends BatchMapper<HolidayRule> {

    /**
     * 查询假日规则主数据列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<HolidayRuleVO> selectHolidayRuleList(HolidayRuleDTO query);
}
