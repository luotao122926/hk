package com.hk.basicdata.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.resource.domain.PoolConsumable;
import com.hk.basicdata.resource.domain.dto.PoolConsumableDTO;
import com.hk.basicdata.resource.domain.vo.PoolConsumableVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 资源池耗材消耗业务接口。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
public interface IPoolConsumableService extends IService<PoolConsumable> {

    /**
     * 查询资源池耗材消耗列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<PoolConsumableVO> selectPoolConsumableList(PoolConsumableDTO query);

    /**
     * 校验关联及字段后新增资源池耗材消耗。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     * @throws ServiceException 关联或字段校验失败时抛出
     */
    boolean insertPoolConsumable(PoolConsumableDTO dto);

    /**
     * 校验关联及字段后更新资源池耗材消耗。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updatePoolConsumable(PoolConsumableDTO dto);
}
