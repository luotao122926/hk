package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.exception.ServiceException;
import com.hk.system.domain.SysMenuPage;
import com.hk.system.domain.SysPage;
import com.hk.system.mapper.SysMenuPageMapper;
import com.hk.system.mapper.SysPageBtnMapper;
import com.hk.system.mapper.SysPageColumnMapper;
import com.hk.system.mapper.SysPageMapper;
import com.hk.system.mapper.SysRoleBtnMapper;
import com.hk.system.mapper.SysRoleColumnMapper;
import com.hk.system.mapper.SysRolePageMapper;
import com.hk.system.mapper.SysSystemMenuMapper;
import com.hk.system.service.ISysPageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 页面管理服务实现。
 *
 * @author hk
 * @date 2026-08-11 10:21:00
 */
@Service
public class SysPageServiceImpl extends ServiceImpl<SysPageMapper, SysPage> implements ISysPageService {
    @Resource
    private SysPageMapper pageMapper;
    @Resource
    private SysMenuPageMapper menuPageMapper;
    @Resource
    private SysSystemMenuMapper systemMenuMapper;

    @Resource
    private SysPageBtnMapper pageBtnMapper;

    @Resource
    private SysPageColumnMapper pageColumnMapper;

    @Resource
    private SysRolePageMapper rolePageMapper;

    @Resource
    private SysRoleBtnMapper roleBtnMapper;

    @Resource
    private SysRoleColumnMapper roleColumnMapper;

    @Override
    public List<SysPage> selectPageList(SysPage query) {
        return pageMapper.selectPageList(query);
    }

    @Override
    public List<SysPage> selectPageAll() {
        return pageMapper.selectPageAll();
    }

    @Override
    public List<SysPage> selectPageOptions(Long systemId, Long menuId) {
        return pageMapper.selectPageOptions(systemId, menuId);
    }

    @Override
    public SysPage selectPageById(Long pageId, Long systemId) {
        return pageMapper.selectPageById(pageId);
    }

    @Override
    public SysMenuPage selectPageRelation(Long pageId, Long systemId) {
        if (systemId == null) {
            return menuPageMapper.selectByPageId(pageId);
        }
        return menuPageMapper.selectBySystemAndPage(systemId, pageId);
    }

    @Override
    public int insertPage(SysPage page) {
        return pageMapper.insertPage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertPageWithMenu(SysPage page, Long systemId, Long menuId) {
        validatePageRelation(page, systemId, menuId);
        int rows = pageMapper.insertPage(page);
        savePageRelation(page.getPageId(), systemId, menuId);
        return rows;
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
    public int updatePageWithMenu(SysPage page, Long systemId, Long menuId) {
        validatePageRelation(page, systemId, menuId);
        int rows = pageMapper.updatePage(page);
        savePageRelation(page.getPageId(), systemId, menuId);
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
        roleColumnMapper.deleteByPageIds(pageIds);
        roleBtnMapper.deleteByPageIds(pageIds);
        rolePageMapper.deleteByPageIds(pageIds);
        pageColumnMapper.deleteByPageIds(pageIds);
        pageBtnMapper.deleteByPageIds(pageIds);
        menuPageMapper.deleteByPageIds(pageIds);
        return pageMapper.deletePageByIds(pageIds);
    }

    /**
     * 校验系统、菜单和父页面关系。
     *
     * @param page 页面信息
     * @param systemId 系统标识
     * @param menuId 菜单标识
     */
    private void validatePageRelation(SysPage page, Long systemId, Long menuId) {
        if (systemId == null || menuId == null) {
            throw new ServiceException("所属系统和所属菜单不能为空");
        }
        List<Long> validMenuIds = systemMenuMapper.selectMenuIdsBySystemAndMenuIds(
                systemId, Collections.singletonList(menuId));
        if (validMenuIds == null || validMenuIds.isEmpty()) {
            throw new ServiceException("所选菜单不属于当前系统");
        }
        Long parentId = page.getParentId();
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (page.getPageId() != null && page.getPageId().equals(parentId)) {
            throw new ServiceException("父页面不能选择当前页面");
        }
        SysMenuPage parentRelation = menuPageMapper.selectBySystemAndPage(systemId, parentId);
        if (parentRelation == null || !menuId.equals(parentRelation.getMenuId())) {
            throw new ServiceException("父页面不属于当前菜单");
        }
    }

    /**
     * 保存页面在指定系统中的菜单关联。
     *
     * @param pageId 页面标识
     * @param systemId 系统标识
     * @param menuId 菜单标识
     */
    private void savePageRelation(Long pageId, Long systemId, Long menuId) {
        if (pageId == null) {
            throw new ServiceException("页面保存失败，未生成页面标识");
        }
        SysMenuPage previousRelation = menuPageMapper.selectBySystemAndPage(systemId, pageId);
        if (previousRelation != null && !Objects.equals(previousRelation.getMenuId(), menuId)) {
            roleColumnMapper.deleteBySystemAndPage(systemId, pageId);
            roleBtnMapper.deleteBySystemAndPage(systemId, pageId);
            rolePageMapper.deleteBySystemAndPage(systemId, pageId);
            pageColumnMapper.deleteBySystemAndPage(systemId, pageId);
            pageBtnMapper.deleteBySystemAndPage(systemId, pageId);
        }
        menuPageMapper.deleteBySystemAndPage(systemId, pageId);
        SysMenuPage relation = new SysMenuPage();
        relation.setSystemId(systemId);
        relation.setMenuId(menuId);
        relation.setPageId(pageId);
        menuPageMapper.batchInsert(Collections.singletonList(relation));
    }
}
