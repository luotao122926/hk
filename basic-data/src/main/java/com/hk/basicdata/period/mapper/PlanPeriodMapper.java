package com.hk.basicdata.period.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.basicdata.period.domain.PlanPeriod;
import com.hk.basicdata.period.domain.vo.PlanPeriodVO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * 全局计划周期持久化接口。
 *
 * @author hk
 * @date 2026-11-16 10:00:00
 */
public interface PlanPeriodMapper extends BatchMapper<PlanPeriod> {

    /**
     * 查询唯一的全局周期配置。
     *
     * @return 当前配置，未配置时为空
     */
    PlanPeriodVO selectCurrentPeriod();

    /**
     * 在保存事务中锁定唯一的配置行。
     *
     * @return 当前配置，首次配置时为空
     */
    PlanPeriodVO lockCurrentPeriod();

    /**
     * 修改唯一配置并写入严格递增的审计时间，避免同毫秒保存绕过并发检查。
     *
     * @param period 内部持久化配置
     * @param modifiedAt 服务计算的修改时间
     * @return 更新行数
     */
    int updateCurrentPeriod(@Param("period") PlanPeriod period, @Param("modifiedAt") Date modifiedAt);
}
