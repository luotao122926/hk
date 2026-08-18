package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.Btn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BtnMapper extends BaseMapper<Btn> {

    List<Btn> selectBtnList(@Param("query") Btn query);

    List<Btn> selectBtnAll();

    Btn selectBtnById(@Param("btnId") Long btnId);

    int insertBtn(@Param("btn") Btn btn);

    int batchInsert(@Param("list") List<Btn> list);

    int updateBtn(@Param("btn") Btn btn);

    int batchUpdate(@Param("list") List<Btn> list);

    int deleteBtnById(@Param("btnId") Long btnId);

    int deleteBtnByIds(@Param("btnIds") Long[] btnIds);

}
