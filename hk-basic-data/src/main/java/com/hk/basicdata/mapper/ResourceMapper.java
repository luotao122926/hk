package com.hk.basicdata.mapper;

import com.hk.basicdata.domain.Resource;
import com.hk.basicdata.domain.dto.ResourceDTO;
import com.hk.basicdata.domain.vo.ResourceVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 资源持久化接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
public interface ResourceMapper extends BatchMapper<Resource> {

    /**
     * 查询资源列表。
     *
     * @param query 查询条件
     * @return 资源列表
     */
    List<ResourceVO> selectResourceList(ResourceDTO query);
}
