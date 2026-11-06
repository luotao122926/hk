package com.hk.basicdata.calendar.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftRuleVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 班次规则业务接口。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
public interface IShiftRuleService extends IService<ShiftRule> {

    /**
     * 查询应用页面数据权限的班次规则列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<ShiftRuleVO> selectShiftRuleList(ShiftRuleDTO query);

    /**
     * 校验关联并新增班次规则。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联或字段校验失败时抛出
     */
    boolean insertShiftRule(ShiftRuleDTO dto);

    /**
     * 校验关联并更新班次规则。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateShiftRule(ShiftRuleDTO dto);
}
