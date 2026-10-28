package com.hk.demand.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.demand.domain.Demand;
import com.hk.demand.domain.dto.DemandDTO;
import com.hk.demand.domain.vo.DemandVO;
import java.util.List;

/**
 * 其他需求业务接口。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
public interface IDemandService extends IService<Demand> {

    /**
     * 查询受页面数据权限管控的其他需求。
     *
     * @param query 查询条件
     * @return 业务数据列表
     */
    List<DemandVO> selectDemandList(DemandDTO query);

    /**
     * 校验并保存其他需求。
     *
     * @param dto 请求数据
     * @param update 是否更新已有数据
     * @return 是否保存成功
     */
    boolean saveDemand(DemandDTO dto, boolean update);
}
