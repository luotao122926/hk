package com.hk.basicdata.calendar.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.calendar.domain.ExceptionCalendar;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.calendar.domain.vo.ExceptionCalendarVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 异常日历业务接口。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
public interface IExceptionCalendarService extends IService<ExceptionCalendar> {

    /**
     * 查询应用页面数据权限的异常日历列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<ExceptionCalendarVO> selectExceptionCalendarList(ExceptionCalendarDTO query);

    /**
     * 校验关联并新增异常日历。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联或字段校验失败时抛出
     */
    boolean insertExceptionCalendar(ExceptionCalendarDTO dto);

    /**
     * 校验关联并更新异常日历。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateExceptionCalendar(ExceptionCalendarDTO dto);
}
