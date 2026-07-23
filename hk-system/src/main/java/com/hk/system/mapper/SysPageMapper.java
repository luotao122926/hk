package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysPage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysPageMapper extends BaseMapper<SysPage> {
    List<SysPage> selectPageList(@Param("query") SysPage query);

    List<SysPage> selectPageAll();

    SysPage selectPageById(@Param("pageId") Long pageId);

    int insertPage(@Param("page") SysPage page);

    int batchInsert(@Param("list") List<SysPage> list);

    int updatePage(@Param("page") SysPage page);

    int batchUpdate(@Param("list") List<SysPage> list);

    int countByMenuId(@Param("menuId") Long menuId);

    int deletePageById(@Param("pageId") Long pageId);

    int deletePageByIds(@Param("pageIds") Long[] pageIds);
}
