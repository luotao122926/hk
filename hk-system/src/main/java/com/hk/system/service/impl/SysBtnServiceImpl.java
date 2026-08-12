package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.system.domain.SysBtn;
import com.hk.system.mapper.SysBtnMapper;
import com.hk.system.mapper.SysPageBtnMapper;
import com.hk.system.mapper.SysRoleBtnMapper;
import com.hk.system.service.ISysBtnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SysBtnServiceImpl extends ServiceImpl<SysBtnMapper, SysBtn> implements ISysBtnService {

    @Resource
    private SysBtnMapper btnMapper;

    @Resource
    private SysRoleBtnMapper roleBtnMapper;

    @Resource
    private SysPageBtnMapper pageBtnMapper;

    public List<SysBtn> selectBtnList(SysBtn query) {
        return btnMapper.selectBtnList(query);
    }

    public List<SysBtn> selectBtnAll() {
        return btnMapper.selectBtnAll();
    }

    public SysBtn selectBtnById(Long btnId) {
        return btnMapper.selectBtnById(btnId);
    }

    public int insertBtn(SysBtn btn) {
        return btnMapper.insertBtn(btn);
    }

    public int updateBtn(SysBtn btn) {
        return btnMapper.updateBtn(btn);
    }

    @Transactional(rollbackFor = Exception.class)
    public int batchInsert(List<SysBtn> list) {
        return list == null || list.isEmpty() ? 0 : btnMapper.batchInsert(list);
    }

    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<SysBtn> list) {
        return list == null || list.isEmpty() ? 0 : btnMapper.batchUpdate(list);
    }

    @Transactional(rollbackFor = Exception.class)
    public int deleteBtnByIds(Long[] btnIds) {
        if (btnIds == null || btnIds.length == 0) {
            return 0;
        }
        roleBtnMapper.deleteByBtnIds(btnIds);
        pageBtnMapper.deleteByBtnIds(btnIds);
        return btnMapper.deleteBtnByIds(btnIds);
    }
}
