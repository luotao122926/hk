package com.hk.basicdata.period.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.period.domain.PlanPeriod;
import com.hk.basicdata.period.domain.dto.PlanPeriodDTO;
import com.hk.basicdata.period.domain.vo.PlanPeriodVO;

/**
 * 全局计划周期服务，不提供新增多个周期或删除周期的业务入口。
 *
 * @author hk
 * @date 2026-11-16 10:00:00
 */
public interface IPlanPeriodService extends IService<PlanPeriod> {

    /**
     * 获取当前配置及计算后的日期边界。
     *
     * @return 当前周期，尚未配置时为空
     */
    PlanPeriodVO getCurrentPeriod();

    /**
     * 校验并预览周期，不写入数据库。
     *
     * @param dto 周期配置
     * @return 计算后的周期
     * @throws ServiceException 配置或日期范围不合法时抛出
     */
    PlanPeriodVO previewPeriod(PlanPeriodDTO dto);

    /**
     * 原子保存唯一的周期配置，并拒绝覆盖其他用户的修改。
     *
     * @param dto 周期配置及读取时的修改时间
     * @return 保存后的周期
     * @throws ServiceException 配置不合法或已经被其他用户调整时抛出
     */
    PlanPeriodVO savePeriod(PlanPeriodDTO dto);
}
