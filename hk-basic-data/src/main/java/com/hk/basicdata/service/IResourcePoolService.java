package com.hk.basicdata.service;

import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.dto.ResourcePoolDTO;
import com.hk.basicdata.domain.vo.ResourcePoolVO;
import com.baomidou.mybatisplus.extension.service.IService;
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
     * 校验编码和计划地点关联后保存资源池。
     *
     * @param dto 资源池数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    boolean saveResourcePool(ResourcePoolDTO dto, boolean update);
}
