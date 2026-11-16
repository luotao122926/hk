package com.hk.basicdata.period.convert;

import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.basicdata.period.domain.PlanPeriod;
import com.hk.basicdata.period.domain.dto.PlanPeriodDTO;
import com.hk.basicdata.period.domain.vo.PlanPeriodVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 计划周期请求、持久化对象和日期视图的显式转换器。
 *
 * @author hk
 * @date 2026-11-16 10:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface PlanPeriodConvert {

    /**
     * 转换可写业务配置，单例标识和审计字段由服务控制。
     *
     * @param source 配置参数
     * @return 持久化对象
     */
    @Mapping(target = "status", ignore = true)
    PlanPeriod toEntity(PlanPeriodDTO source);

    /**
     * 将配置转换为区间视图，派生日期由业务服务补齐。
     *
     * @param source 持久化配置
     * @return 区间视图
     */
    @Mapping(target = "updateTime", ignore = true)
    PlanPeriodVO toVo(PlanPeriod source);

    /**
     * 将数据库查询视图转换为内部持久化模型。
     *
     * @param source 数据库查询视图
     * @return 内部配置模型
     */
    @Mapping(target = "updateTime", ignore = true)
    PlanPeriod toEntityFromVo(PlanPeriodVO source);
}
