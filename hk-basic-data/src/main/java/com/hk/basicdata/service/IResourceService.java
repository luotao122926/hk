package com.hk.basicdata.service;

import com.hk.basicdata.domain.Resource;
import com.hk.basicdata.domain.dto.ResourceDTO;
import com.hk.basicdata.domain.vo.ResourceVO;
import com.baomidou.mybatisplus.extension.service.IService;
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
     * 校验编码和资源池关联后保存资源。
     *
     * @param dto 资源数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    boolean saveResource(ResourceDTO dto, boolean update);
}
