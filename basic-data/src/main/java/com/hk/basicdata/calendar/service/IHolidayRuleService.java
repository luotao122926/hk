package com.hk.basicdata.calendar.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.calendar.domain.HolidayRule;
import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.calendar.domain.vo.HolidayRuleVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 假日规则业务接口。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
public interface IHolidayRuleService extends IService<HolidayRule> {

    /**
     * 查询应用页面数据权限的假日规则列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<HolidayRuleVO> selectHolidayRuleList(HolidayRuleDTO query);

    /**
     * 校验关联并新增假日规则。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联或字段校验失败时抛出
     */
    boolean insertHolidayRule(HolidayRuleDTO dto);

    /**
     * 校验关联并更新假日规则。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateHolidayRule(HolidayRuleDTO dto);
}
