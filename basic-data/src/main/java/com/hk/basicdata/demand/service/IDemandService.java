package com.hk.basicdata.demand.service;

import com.hk.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.demand.domain.Demand;
import com.hk.basicdata.demand.domain.dto.DemandDTO;
import com.hk.basicdata.demand.domain.vo.DemandVO;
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
     * 校验并新增其他需求。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertDemand(DemandDTO dto);

    /**
     * 校验并更新其他需求。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateDemand(DemandDTO dto);
}
