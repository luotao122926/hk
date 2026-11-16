package com.hk.basicdata.calendar.mapper;

import com.hk.basicdata.calendar.domain.ShiftGroupCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ShiftGroupCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftGroupCalendarInstanceVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 班组日历实例数据映射接口。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
public interface ShiftGroupCalendarInstanceMapper extends BatchMapper<ShiftGroupCalendarInstance> {

    /**
     * 查询班组日历实例主数据列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<ShiftGroupCalendarInstanceVO> selectShiftGroupCalendarInstanceList(ShiftGroupCalendarInstanceDTO query);

    /**
     * 根据日期和班次规则定位唯一记录，不受页面权限过滤影响。
     *
     * @param query 日期与班次规则
     * @return 已有记录，不存在时为空
     */
    ShiftGroupCalendarInstanceVO selectByCalendarKey(ShiftGroupCalendarInstanceDTO query);
}
