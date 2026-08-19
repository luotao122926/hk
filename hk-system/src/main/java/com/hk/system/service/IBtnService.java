package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.Btn;

import java.util.List;

/**
 * 页面按钮管理服务接口。
 *
 * @author hk
 * @date 2026-08-19 10:50:00
 */
public interface IBtnService extends IService<Btn> {

    List<Btn> selectBtnList(Btn query);

    List<Btn> selectBtnAll();

    Btn selectBtnById(Long btnId);

    int insertBtn(Btn btn);

    int batchInsert(List<Btn> list);

    int updateBtn(Btn btn);

    int batchUpdate(List<Btn> list);

    int deleteBtnByIds(Long[] btnIds);
}
