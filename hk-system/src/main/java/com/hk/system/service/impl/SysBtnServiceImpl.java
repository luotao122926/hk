package com.hk.system.service.impl;

import com.hk.system.domain.SysBtn;
import com.hk.system.domain.SysMenuPage;
import com.hk.system.domain.SysPageBtn;
import com.hk.system.mapper.SysBtnMapper;
import com.hk.system.mapper.SysMenuPageMapper;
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
    @Resource private SysMenuPageMapper menuPageMapper;
    public List<SysBtn> selectBtnList(SysBtn query) { return btnMapper.selectBtnList(query); }
    public List<SysBtn> selectBtnAll() { return btnMapper.selectBtnAll(); }
    public SysBtn selectBtnById(Long btnId) { return btnMapper.selectBtnById(btnId); }
    @Transactional(rollbackFor = Exception.class)
    public int insertBtn(SysBtn btn) {
        SysMenuPage binding = requirePageBinding(btn.getPageId());
        int rows = btnMapper.insertBtn(btn);
        insertBinding(btn.getBtnId(), binding);
        return rows;
    }
    @Transactional(rollbackFor = Exception.class)
    public int batchInsert(List<SysBtn> list) {
        if (list == null || list.isEmpty()) return 0;
        int rows = 0;
        for (SysBtn btn : list) rows += insertBtn(btn);
        return rows;
    }
    @Transactional(rollbackFor = Exception.class)
    public int updateBtn(SysBtn btn) {
        SysMenuPage binding = requirePageBinding(btn.getPageId());
        int rows = btnMapper.updateBtn(btn);
        pageBtnMapper.deleteByBtnIds(new Long[]{btn.getBtnId()});
        insertBinding(btn.getBtnId(), binding);
        return rows;
    }
    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<SysBtn> list) {
        if (list == null || list.isEmpty()) return 0;
        int rows = 0;
        for (SysBtn btn : list) rows += updateBtn(btn);
        return rows;
    }
    @Transactional(rollbackFor = Exception.class)
    public int deleteBtnByIds(Long[] btnIds) {
        if (btnIds == null || btnIds.length == 0) return 0;
        pageBtnMapper.deleteByBtnIds(btnIds);
        return btnMapper.deleteBtnByIds(btnIds);
    }

    private SysMenuPage requirePageBinding(Long pageId) {
        SysMenuPage binding = menuPageMapper.selectByPageId(pageId);
        if (binding == null) {
            throw new com.hk.common.core.exception.ServiceException("所选页面尚未关联菜单，无法绑定按钮");
        }
        return binding;
    }

    private void insertBinding(Long btnId, SysMenuPage binding) {
        SysPageBtn relation = new SysPageBtn();
        relation.setSystemId(binding.getSystemId());
        relation.setMenuId(binding.getMenuId());
        relation.setPageId(binding.getPageId());
        relation.setBtnId(btnId);
        pageBtnMapper.batchInsert(List.of(relation));
    }
}
