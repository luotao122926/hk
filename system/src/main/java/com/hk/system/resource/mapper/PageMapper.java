package com.hk.system.resource.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.resource.domain.Page;
import com.hk.system.resource.domain.dto.PageDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 页面数据访问接口。
 *
 * @author hk
 * @date 2026-08-10
 */
public interface PageMapper extends BatchMapper<Page> {
    List<Page> selectPageList(@Param("query") PageDTO query);

    List<Page> selectPageAll();

    /**
     * 按系统和菜单查询页面选项。
     *
     * @param systemId 系统标识
     * @param menuId   菜单标识
     * @return 页面选项列表
     */
    List<Page> selectPageOptions(@Param("systemId") Long systemId,
                                 @Param("menuId") Long menuId);

    int countByMenuId(@Param("menuId") Long menuId);

}
