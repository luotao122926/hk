package com.hk.basicdata.planning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.dto.PlanLocationDTO;
import com.hk.basicdata.planning.domain.vo.PlanLocationVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 计划地点业务接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
public interface IPlanLocationService extends IService<PlanLocation> {

    /**
     * 查询计划地点列表。
     *
     * @param query 查询条件
     * @return 计划地点列表
     */
    List<PlanLocationVO> selectPlanLocationList(PlanLocationDTO query);

    /**
     * 校验并新增计划地点。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertPlanLocation(PlanLocationDTO dto);

    /**
     * 校验并更新计划地点。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updatePlanLocation(PlanLocationDTO dto);
}

