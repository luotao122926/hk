package com.hk.basicdata.service;

import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.dto.PlanLocationDTO;
import com.hk.basicdata.domain.vo.PlanLocationVO;
import com.baomidou.mybatisplus.extension.service.IService;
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
     * 校验编码和组织关联后保存计划地点。
     *
     * @param dto 计划地点数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    boolean savePlanLocation(PlanLocationDTO dto, boolean update);
}

