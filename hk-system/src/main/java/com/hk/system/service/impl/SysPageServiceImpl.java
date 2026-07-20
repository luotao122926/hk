package com.hk.system.service.impl;

import com.hk.common.core.exception.ServiceException;
import com.hk.system.domain.SysMenuPage;
import com.hk.system.domain.SysPage;
import com.hk.system.domain.SysPageBtn;
import com.hk.system.domain.SysPageColumn;
import com.hk.system.mapper.SysMenuPageMapper;
import com.hk.system.mapper.SysPageBtnMapper;
import com.hk.system.mapper.SysPageColumnMapper;
import com.hk.system.mapper.SysPageMapper;
import com.hk.system.mapper.SysSystemMenuMapper;
import com.hk.system.service.ISysPageService;
import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SysPageServiceImpl implements ISysPageService {
    @Resource private SysPageMapper pageMapper;
    @Resource private SysMenuPageMapper menuPageMapper;
    @Resource private SysPageBtnMapper pageBtnMapper;
    @Resource private SysPageColumnMapper pageColumnMapper;
    @Resource private SysSystemMenuMapper systemMenuMapper;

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
        SysPage page = pageMapper.selectPageById(pageId);
        if (page != null && systemId != null) {
            page.setSystemId(systemId);
            List<Long> menuIds = menuPageMapper.selectMenuIds(systemId, pageId);
            page.setMenuId(menuIds.isEmpty() ? null : menuIds.get(0));
            page.setMenuIds(menuIds.toArray(new Long[0]));
            page.setBtnIds(pageBtnMapper.selectBtnIds(systemId, pageId).toArray(new Long[0]));
            page.setColumnIds(pageColumnMapper.selectColumnIds(systemId, pageId).toArray(new Long[0]));
        }
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertPage(SysPage page) {
        int rows = pageMapper.insertPage(page);
        replaceBindings(page);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchInsert(List<SysPage> list) {
        return list == null || list.isEmpty() ? 0 : pageMapper.batchInsert(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePage(SysPage page) {
        int rows = pageMapper.updatePage(page);
        replaceBindings(page);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<SysPage> list) {
        return list == null || list.isEmpty() ? 0 : pageMapper.batchUpdate(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deletePageByIds(Long[] pageIds) {
        if (pageIds == null || pageIds.length == 0) {
            return 0;
        }
        menuPageMapper.deleteByPageIds(pageIds);
        pageBtnMapper.deleteByPageIds(pageIds);
        pageColumnMapper.deleteByPageIds(pageIds);
        return pageMapper.deletePageByIds(pageIds);
    }

    private void replaceBindings(SysPage page) {
        if (page.getSystemId() == null) {
            return;
        }
        if (page.getPageId() == null) {
            throw new ServiceException("保存页面绑定前必须先生成页面ID");
        }
        Long systemId = page.getSystemId();
        Long pageId = page.getPageId();
        menuPageMapper.deleteBySystemAndPage(systemId, pageId);
        pageBtnMapper.deleteBySystemAndPage(systemId, pageId);
        pageColumnMapper.deleteBySystemAndPage(systemId, pageId);

        Long menuId = page.getMenuId();
        if (menuId == null) {
            List<Long> legacyMenuIds = distinct(page.getMenuIds());
            menuId = legacyMenuIds.isEmpty() ? null : legacyMenuIds.get(0);
        }
        List<Long> menuIds = menuId == null ? List.of() : List.of(menuId);
        if (!menuIds.isEmpty()
                && systemMenuMapper.selectMenuIdsBySystemAndMenuIds(systemId, menuIds).size() != menuIds.size()) {
            throw new ServiceException("页面只能绑定当前系统已关联的菜单");
        }
        List<SysMenuPage> menuPages = menuIds.stream().map(selectedMenuId -> {
            SysMenuPage relation = new SysMenuPage();
            relation.setSystemId(systemId);
            relation.setMenuId(selectedMenuId);
            relation.setPageId(pageId);
            return relation;
        }).toList();
        if (!menuPages.isEmpty()) {
            menuPageMapper.batchInsert(menuPages);
        }

        Long bindingMenuId = menuId;
        if (bindingMenuId == null && page.getBtnIds() != null && page.getBtnIds().length > 0) {
            throw new ServiceException("页面绑定按钮前必须先选择关联菜单");
        }
        List<SysPageBtn> pageBtns = distinct(page.getBtnIds()).stream().map(btnId -> {
            SysPageBtn relation = new SysPageBtn();
            relation.setSystemId(systemId);
            relation.setMenuId(bindingMenuId);
            relation.setPageId(pageId);
            relation.setBtnId(btnId);
            return relation;
        }).toList();
        if (!pageBtns.isEmpty()) {
            pageBtnMapper.batchInsert(pageBtns);
        }

        List<SysPageColumn> pageColumns = distinct(page.getColumnIds()).stream().map(columnId -> {
            SysPageColumn relation = new SysPageColumn();
            relation.setSystemId(systemId);
            relation.setPageId(pageId);
            relation.setColumnId(columnId);
            return relation;
        }).toList();
        if (!pageColumns.isEmpty()) {
            pageColumnMapper.batchInsert(pageColumns);
        }
    }

    private List<Long> distinct(Long[] ids) {
        return ids == null ? List.of() : Arrays.stream(ids).filter(id -> id != null).distinct().toList();
    }
}
