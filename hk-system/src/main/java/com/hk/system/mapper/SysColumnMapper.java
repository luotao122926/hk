package com.hk.system.mapper;

import com.hk.system.domain.SysColumn;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SysColumnMapper {
    List<SysColumn> selectColumnList(@Param("query") SysColumn query);
    List<SysColumn> selectColumnAll();
    SysColumn selectColumnById(@Param("columnId") Long columnId);
    int insertColumn(@Param("column") SysColumn column);
    int batchInsert(@Param("list") List<SysColumn> list);
    int updateColumn(@Param("column") SysColumn column);
    int batchUpdate(@Param("list") List<SysColumn> list);
    int deleteColumnById(@Param("columnId") Long columnId);
    int deleteColumnByIds(@Param("columnIds") Long[] columnIds);
}
