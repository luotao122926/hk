package com.hk.basicdata.mapper;

import com.hk.basicdata.domain.ExceptionCalendar;
import com.hk.basicdata.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.domain.vo.ExceptionCalendarVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 异常日历数据映射接口。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
public interface ExceptionCalendarMapper extends BatchMapper<ExceptionCalendar> {

    /**
     * 查询异常日历主数据列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<ExceptionCalendarVO> selectExceptionCalendarList(ExceptionCalendarDTO query);
}
