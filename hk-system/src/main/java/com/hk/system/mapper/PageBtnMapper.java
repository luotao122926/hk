package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.PageBtn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PageBtnMapper extends BaseMapper<PageBtn> {
    List<PageBtn> selectPageBtnList(@Param("query") PageBtn query);

    PageBtn selectByBtnId(@Param("btnId") Long btnId);

    List<Long> selectBtnIds(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int batchInsert(@Param("list") List<PageBtn> list);

    int deleteBySystemAndPage(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    int deleteByBtnIds(@Param("btnIds") Long[] btnIds);

    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);
}
