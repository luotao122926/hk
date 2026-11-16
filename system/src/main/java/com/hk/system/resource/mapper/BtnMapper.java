package com.hk.system.resource.mapper;

import com.hk.system.resource.domain.dto.BtnDTO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.resource.domain.Btn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 页面按钮数据访问接口。
 *
 * @author hk
 * @date 2026-08-19 10:45:00
 */
public interface BtnMapper extends BatchMapper<Btn> {

    List<Btn> selectBtnList(@Param("query") BtnDTO query);

    List<Btn> selectBtnAll();

}
