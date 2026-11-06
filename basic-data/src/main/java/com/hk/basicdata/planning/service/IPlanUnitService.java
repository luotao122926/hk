package com.hk.basicdata.planning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.planning.domain.PlanUnit;
import com.hk.basicdata.planning.domain.dto.PlanUnitDTO;
import com.hk.basicdata.planning.domain.vo.PlanUnitVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 计划单元业务接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface IPlanUnitService extends IService<PlanUnit> {

    /**
     * 查询权限范围内的计划单元。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    List<PlanUnitVO> selectPlanUnitList(PlanUnitDTO query);

    /**
     * 校验并新增计划单元。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertPlanUnit(PlanUnitDTO dto);

    /**
     * 校验并更新计划单元。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updatePlanUnit(PlanUnitDTO dto);

    /**
     * 删除尚未配置计划参数的计划单元。
     *
     * @param ids 计划单元标识
     * @return 删除结果
     */
    boolean removePlanUnits(List<Long> ids);
}

