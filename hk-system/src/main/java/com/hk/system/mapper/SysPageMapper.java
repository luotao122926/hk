package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysPage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 页面数据访问接口。
 *
 * @author hk
 * @date 2026-08-10
 */
public interface SysPageMapper extends BaseMapper<SysPage> {
    List<SysPage> selectPageList(@Param("query") SysPage query);

    List<SysPage> selectPageAll();

    /**
     * 按系统和菜单查询页面选项。
     *
     * @param systemId 系统标识
     * @param menuId 菜单标识
     * @return 页面选项列表
     */
    List<SysPage> selectPageOptions(@Param("systemId") Long systemId,
                                    @Param("menuId") Long menuId);

    SysPage selectPageById(@Param("pageId") Long pageId);

    int insertPage(@Param("page") SysPage page);

    int batchInsert(@Param("list") List<SysPage> list);

    int updatePage(@Param("page") SysPage page);

    int batchUpdate(@Param("list") List<SysPage> list);

    int countByMenuId(@Param("menuId") Long menuId);

    int deletePageById(@Param("pageId") Long pageId);

    int deletePageByIds(@Param("pageIds") Long[] pageIds);
}
