package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysMenuPage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysMenuPageMapper extends BaseMapper<SysMenuPage> {
    List<SysMenuPage> selectMenuPageList(@Param("query") SysMenuPage query);

    SysMenuPage selectByPageId(@Param("pageId") Long pageId);

    List<Long> selectMenuIds(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int batchInsert(@Param("list") List<SysMenuPage> list);

    int deleteBySystemAndPage(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    int deleteByMenuId(@Param("menuId") Long menuId);

    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);

    int countByMenuId(@Param("menuId") Long menuId);
}
