package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysPageColumn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysPageColumnMapper extends BaseMapper<SysPageColumn> {
    List<SysPageColumn> selectPageColumnList(@Param("query") SysPageColumn query);

    List<Long> selectColumnIds(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int batchInsert(@Param("list") List<SysPageColumn> list);

    int deleteBySystemAndPage(@Param("systemId") Long systemId, @Param("pageId") Long pageId);

    int deleteByPageIds(@Param("pageIds") Long[] pageIds);

    int deleteByColumnIds(@Param("columnIds") Long[] columnIds);

    int deleteBySystemIds(@Param("systemIds") Long[] systemIds);
}
