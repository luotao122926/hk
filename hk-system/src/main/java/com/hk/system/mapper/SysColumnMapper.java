package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysColumn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysColumnMapper extends BaseMapper<SysColumn> {

    List<SysColumn> selectColumnList(@Param("query") SysColumn query);

    List<SysColumn> selectColumnAll();

    SysColumn selectColumnById(@Param("columnId") Long columnId);

    int insertColumn(@Param("column") SysColumn column);

    int batchInsert(@Param("list") List<SysColumn> list);

    int updateColumn(@Param("column") SysColumn column);

    int batchUpdate(@Param("list") List<SysColumn> list);

    int deleteColumnById(@Param("columnId") Long columnId);

    int deleteColumnByIds(@Param("columnIds") Long[] columnIds);

    List<String> selectColumnCodes(@Param("userId") Long userId, @Param("systemId") Long systemId,
                                   @Param("menuId") Long menuId, @Param("pageId") Long pageId,
                                   @Param("admin") boolean admin);
}
