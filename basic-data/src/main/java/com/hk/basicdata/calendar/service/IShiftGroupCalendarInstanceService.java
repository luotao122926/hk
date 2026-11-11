package com.hk.basicdata.calendar.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.calendar.domain.ShiftGroupCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ShiftGroupCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftGroupCalendarInstanceVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;
import java.math.BigDecimal;

/**
 * 班组日历实例业务接口。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
public interface IShiftGroupCalendarInstanceService extends IService<ShiftGroupCalendarInstance> {

    /**
     * 查询应用页面数据权限的班组日历实例列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<ShiftGroupCalendarInstanceVO> selectShiftGroupCalendarInstanceList(ShiftGroupCalendarInstanceDTO query);

    /**
     * 按业务唯一键保存班组日历实例，存在则更新，否则新增。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     * @throws ServiceException 关联或字段校验失败时抛出
     */
    boolean insertShiftGroupCalendarInstance(ShiftGroupCalendarInstanceDTO dto);

    /**
     * 按业务唯一键保存班组日历实例，未匹配时新增。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     * @throws ServiceException 关联或字段校验失败时抛出
     */
    boolean updateShiftGroupCalendarInstance(ShiftGroupCalendarInstanceDTO dto);
    /**
     * 根据逗号分隔的同日时间段计算有效可用小时数。
     *
     * @param generatedAt HH:mm:ss-HH:mm:ss 格式的时间段
     * @return 保留六位小数的可用小时数，空内容为零
     * @throws ServiceException 格式错误或跨日时抛出
     */
    BigDecimal calculateEffectiveAvailableHours(String generatedAt);
    /**
     * 合并并按开始时间排序可用时间段，回写时间段文本和有效可用小时数。
     *
     * @param item 日历实例
     * @throws ServiceException 时间格式或区间顺序不合法时抛出
     */
    void normalizeAvailableTime(ShiftGroupCalendarInstance item);
}
