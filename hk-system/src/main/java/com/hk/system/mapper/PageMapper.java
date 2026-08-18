package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.Page;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 页面数据访问接口。
 *
 * @author hk
 * @date 2026-08-10
 */
public interface PageMapper extends BaseMapper<Page> {
    List<Page> selectPageList(@Param("query") Page query);

    List<Page> selectPageAll();

    /**
     * 按系统和菜单查询页面选项。
     *
     * @param systemId 系统标识
     * @param menuId 菜单标识
     * @return 页面选项列表
     */
    List<Page> selectPageOptions(@Param("systemId") Long systemId,
                                    @Param("menuId") Long menuId);

    Page selectPageById(@Param("pageId") Long pageId);

    int insertPage(@Param("page") Page page);

    int batchInsert(@Param("list") List<Page> list);

    int updatePage(@Param("page") Page page);

    int batchUpdate(@Param("list") List<Page> list);

    int countByMenuId(@Param("menuId") Long menuId);

    int deletePageById(@Param("pageId") Long pageId);

    int deletePageByIds(@Param("pageIds") Long[] pageIds);
}
