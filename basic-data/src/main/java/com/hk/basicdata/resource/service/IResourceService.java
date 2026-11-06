package com.hk.basicdata.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.resource.domain.Resource;
import com.hk.basicdata.resource.domain.dto.ResourceDTO;
import com.hk.basicdata.resource.domain.vo.ResourceVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 资源业务接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
public interface IResourceService extends IService<Resource> {

    /**
     * 查询资源列表。
     *
     * @param query 查询条件
     * @return 资源列表
     */
    List<ResourceVO> selectResourceList(ResourceDTO query);

    /**
     * 校验并新增资源。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertResource(ResourceDTO dto);

    /**
     * 校验并更新资源。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateResource(ResourceDTO dto);
}
