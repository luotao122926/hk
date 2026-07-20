package com.hk.system.service.impl;

import com.hk.system.domain.SysBtn;
import com.hk.system.mapper.SysBtnMapper;
import com.hk.system.mapper.SysPageBtnMapper;
import com.hk.system.service.ISysBtnService;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SysBtnServiceImpl implements ISysBtnService {
    @Resource private SysBtnMapper btnMapper;
    @Resource private SysPageBtnMapper pageBtnMapper;
    public List<SysBtn> selectBtnList(SysBtn query) { return btnMapper.selectBtnList(query); }
    public List<SysBtn> selectBtnAll() { return btnMapper.selectBtnAll(); }
    public SysBtn selectBtnById(Long btnId) { return btnMapper.selectBtnById(btnId); }
    public int insertBtn(SysBtn btn) { return btnMapper.insertBtn(btn); }
    public int batchInsert(List<SysBtn> list) { return list == null || list.isEmpty() ? 0 : btnMapper.batchInsert(list); }
    public int updateBtn(SysBtn btn) { return btnMapper.updateBtn(btn); }
    public int batchUpdate(List<SysBtn> list) { return list == null || list.isEmpty() ? 0 : btnMapper.batchUpdate(list); }
    @Transactional(rollbackFor = Exception.class)
    public int deleteBtnByIds(Long[] btnIds) {
        if (btnIds == null || btnIds.length == 0) return 0;
        pageBtnMapper.deleteByBtnIds(btnIds);
        return btnMapper.deleteBtnByIds(btnIds);
    }
}
