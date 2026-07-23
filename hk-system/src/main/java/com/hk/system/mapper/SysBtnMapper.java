package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysBtn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysBtnMapper extends BaseMapper<SysBtn> {

    List<SysBtn> selectBtnList(@Param("query") SysBtn query);

    List<SysBtn> selectBtnAll();

    SysBtn selectBtnById(@Param("btnId") Long btnId);

    int insertBtn(@Param("btn") SysBtn btn);

    int batchInsert(@Param("list") List<SysBtn> list);

    int updateBtn(@Param("btn") SysBtn btn);

    int batchUpdate(@Param("list") List<SysBtn> list);

    int deleteBtnById(@Param("btnId") Long btnId);

    int deleteBtnByIds(@Param("btnIds") Long[] btnIds);

    List<Long> selectButtonIds(@Param("userId") Long userId, @Param("systemId") Long systemId,
                               @Param("menuId") Long menuId, @Param("pageId") Long pageId,
                               @Param("admin") boolean admin);
}
