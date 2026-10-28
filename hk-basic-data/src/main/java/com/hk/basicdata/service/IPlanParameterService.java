package com.hk.basicdata.service;

import com.hk.basicdata.domain.PlanParameter;
import com.hk.basicdata.domain.dto.PlanParameterDTO;
import com.hk.basicdata.domain.vo.PlanParameterVO;
import com.baomidou.mybatisplus.extension.service.IService;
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
     * 校验关联及唯一性后保存计划参数。
     *
     * @param dto 待保存数据
     * @param update 是否修改
     * @return 保存结果
     */
    boolean savePlanParameter(PlanParameterDTO dto, boolean update);
}

