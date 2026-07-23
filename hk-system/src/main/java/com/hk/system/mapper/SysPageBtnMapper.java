package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysPageBtn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysPageBtnMapper extends BaseMapper<SysPageBtn> {
    List<SysPageBtn> selectPageBtnList(@Param("query") SysPageBtn query);

    SysPageBtn selectByBtnId(@Param("btnId") Long btnId);

    List<Long> selectBtnIds(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int batchInsert(@Param("list") List<SysPageBtn> list);

    int deleteBySystemAndPage(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    int deleteByBtnIds(@Param("btnIds") Long[] btnIds);

    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);
}
