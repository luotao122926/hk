package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.SysBtn;

import java.util.List;

public interface ISysBtnService extends IService<SysBtn> {

    List<SysBtn> selectBtnList(SysBtn query);

    List<SysBtn> selectBtnAll();

    SysBtn selectBtnById(Long btnId);

    int insertBtn(SysBtn btn);

    int batchInsert(List<SysBtn> list);

    int updateBtn(SysBtn btn);

    int batchUpdate(List<SysBtn> list);

    int deleteBtnByIds(Long[] btnIds);
}
