package com.hk.system.mapper;

import com.hk.system.domain.SysPageBtn;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SysPageBtnMapper {
    List<SysPageBtn> selectPageBtnList(@Param("query") SysPageBtn query);
    SysPageBtn selectByBtnId(@Param("btnId") Long btnId);
    List<Long> selectBtnIds(@Param("systemId") Long systemId, @Param("pageId") Long pageId);
    int batchInsert(@Param("list") List<SysPageBtn> list);
    int deleteBySystemAndPage(@Param("systemId") Long systemId, @Param("pageId") Long pageId);
    int deleteByPageIds(@Param("pageIds") Long[] pageIds);
    int deleteByBtnIds(@Param("btnIds") Long[] btnIds);
    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);
}
