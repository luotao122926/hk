package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.MenuPage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统、菜单和页面关联数据访问接口。
 *
 * @author hk
 * @date 2026-08-10
 */
public interface MenuPageMapper extends BaseMapper<MenuPage> {
    List<MenuPage> selectMenuPageList(@Param("query") MenuPage query);

    MenuPage selectByPageId(@Param("pageId") Long pageId);

    /**
     * 查询页面在指定系统中的菜单关联。
     *
     * @param systemId 系统标识
     * @param pageId 页面标识
     * @return 页面关联信息
     */
    MenuPage selectBySystemAndPage(@Param("systemId") Long systemId,
                                      @Param("pageId") Long pageId);

    List<Long> selectMenuIds(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int batchInsert(@Param("list") List<MenuPage> list);

    int deleteBySystemAndPage(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    int deleteByMenuId(@Param("menuId") Long menuId);

    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);

    int countByMenuId(@Param("menuId") Long menuId);
}
