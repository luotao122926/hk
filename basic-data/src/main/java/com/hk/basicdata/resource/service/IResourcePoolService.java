package com.hk.basicdata.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.dto.ResourcePoolDTO;
import com.hk.basicdata.resource.domain.vo.ResourcePoolVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 资源池业务接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
public interface IResourcePoolService extends IService<ResourcePool> {

    /**
     * 查询资源池列表。
     *
     * @param query 查询条件
     * @return 资源池列表
     */
    List<ResourcePoolVO> selectResourcePoolList(ResourcePoolDTO query);

    /**
     * 校验并新增资源池。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertResourcePool(ResourcePoolDTO dto);

    /**
     * 校验并更新资源池。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateResourcePool(ResourcePoolDTO dto);
}
