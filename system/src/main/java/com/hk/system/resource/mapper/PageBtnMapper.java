package com.hk.system.resource.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.resource.domain.PageBtn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PageBtnMapper extends BatchMapper<PageBtn> {
    List<PageBtn> selectPageBtnList(@Param("query") PageBtn query);

    PageBtn selectByBtnId(@Param("btnId") Long btnId);

    List<Long> selectBtnIds(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int deleteBySystemAndPage(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    int deleteByBtnIds(@Param("btnIds") Long[] btnIds);

    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);

    /**
     * 删除指定菜单下的页面按钮关系。
     *
     * @param menuIds 菜单标识数组
     * @return 删除数量
     */
    int deleteByMenuIds(@Param("menuIds") Long[] menuIds);
}
