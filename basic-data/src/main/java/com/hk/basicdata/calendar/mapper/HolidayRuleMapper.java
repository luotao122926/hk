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
 * @date 2026-11-11 15:27:37
 */
public interface HolidayRuleMapper extends BatchMapper<HolidayRule> {

    /**
     * 查询假日规则主数据列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<HolidayRuleVO> selectHolidayRuleList(HolidayRuleDTO query);

    /**
     * 通过规则编码查询已有记录，用于唯一性校验。
     *
     * @param query 规则编码查询对象
     * @return 已有记录，不存在时返回空
     */
    HolidayRuleVO selectByRuleCode(HolidayRuleDTO query);
}
