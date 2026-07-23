package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.system.domain.SysPage;
import com.hk.system.mapper.SysPageMapper;
import com.hk.system.service.ISysPageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SysPageServiceImpl extends ServiceImpl<SysPageMapper, SysPage> implements ISysPageService {
    @Resource
    private SysPageMapper pageMapper;

    @Override
    public List<SysPage> selectPageList(SysPage query) {
        return pageMapper.selectPageList(query);
    }

    @Override
    public List<SysPage> selectPageAll() {
        return pageMapper.selectPageAll();
    }

    @Override
    public SysPage selectPageById(Long pageId, Long systemId) {
        return pageMapper.selectPageById(pageId);
    }

    @Override
    public int insertPage(SysPage page) {
        return pageMapper.insertPage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchInsert(List<SysPage> list) {
        return list == null || list.isEmpty() ? 0 : pageMapper.batchInsert(list);
    }

    @Override
    public int updatePage(SysPage page) {
        return pageMapper.updatePage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<SysPage> list) {
        return list == null || list.isEmpty() ? 0 : pageMapper.batchUpdate(list);
    }

    @Override
    public int deletePageByIds(Long[] pageIds) {
        return pageIds == null || pageIds.length == 0 ? 0 : pageMapper.deletePageByIds(pageIds);
    }
}
