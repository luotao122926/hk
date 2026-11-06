package com.hk.basicdata.planning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.planning.domain.PlanParameter;
import com.hk.basicdata.planning.domain.dto.PlanParameterDTO;
import com.hk.basicdata.planning.domain.vo.PlanParameterVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 计划参数业务接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface IPlanParameterService extends IService<PlanParameter> {

    /**
     * 查询权限范围内的计划参数。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    List<PlanParameterVO> selectPlanParameterList(PlanParameterDTO query);

    /**
     * 校验并新增计划参数。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertPlanParameter(PlanParameterDTO dto);

    /**
     * 校验并更新计划参数。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updatePlanParameter(PlanParameterDTO dto);
}

