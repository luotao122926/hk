package com.hk.basicdata.service;

import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.domain.dto.PlanUnitDTO;
import com.hk.basicdata.domain.vo.PlanUnitVO;
import com.baomidou.mybatisplus.extension.service.IService;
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
     * 校验关联及唯一性后保存计划单元。
     *
     * @param dto 待保存数据
     * @param update 是否修改
     * @return 保存结果
     */
    boolean savePlanUnit(PlanUnitDTO dto, boolean update);

    /**
     * 删除尚未配置计划参数的计划单元。
     *
     * @param ids 计划单元标识
     * @return 删除结果
     */
    boolean removePlanUnits(List<Long> ids);
}

