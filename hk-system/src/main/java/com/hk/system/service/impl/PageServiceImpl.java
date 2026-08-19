package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.exception.ServiceException;
import com.hk.system.domain.MenuPage;
import com.hk.system.domain.Page;
import com.hk.system.mapper.MenuPageMapper;
import com.hk.system.mapper.PageBtnMapper;
import com.hk.system.mapper.ColumnMapper;
import com.hk.system.mapper.PageMapper;
import com.hk.system.mapper.RoleBtnMapper;
import com.hk.system.mapper.RoleColumnMapper;
import com.hk.system.mapper.RolePageMapper;
import com.hk.system.mapper.SystemMenuMapper;
import com.hk.system.service.IPageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 页面管理服务实现。
 *
 * @author hk
 * @date 2026-08-11 10:21:00
 */
@Service
public class PageServiceImpl extends ServiceImpl<PageMapper, Page> implements IPageService {
    @Resource
    private PageMapper pageMapper;

    @Resource
    private MenuPageMapper menuPageMapper;
    @Resource
    private SystemMenuMapper systemMenuMapper;

    @Resource
    private PageBtnMapper pageBtnMapper;

    @Resource
    private ColumnMapper columnMapper;

    @Resource
    private RolePageMapper rolePageMapper;

    @Resource
    private RoleBtnMapper roleBtnMapper;

    @Resource
    private RoleColumnMapper roleColumnMapper;

    @Override
    public List<Page> selectPageList(Page query) {
        return pageMapper.selectPageList(query);
    }

    @Override
    public List<Page> selectPageAll() {
        return pageMapper.selectPageAll();
    }

    @Override
    public List<Page> selectPageOptions(Long systemId, Long menuId) {
        return pageMapper.selectPageOptions(systemId, menuId);
    }

    @Override
    public Page selectPageById(Long pageId, Long systemId) {
        return pageMapper.selectPageById(pageId);
    }

    @Override
    public MenuPage selectPageRelation(Long pageId, Long systemId) {
        if (systemId == null) {
            return menuPageMapper.selectByPageId(pageId);
        }
        return menuPageMapper.selectBySystemAndPage(systemId, pageId);
    }

    @Override
    public int insertPage(Page page) {
        return pageMapper.insertPage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertPageWithMenu(Page page, Long systemId, Long menuId) {
        validatePageRelation(page, systemId, menuId);
        int rows = pageMapper.insertPage(page);
        savePageRelation(page.getPageId(), systemId, menuId);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchInsert(List<Page> list) {
        return list == null || list.isEmpty() ? 0 : pageMapper.batchInsert(list);
    }

    @Override
    public int updatePage(Page page) {
        return pageMapper.updatePage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePageWithMenu(Page page, Long systemId, Long menuId) {
        validatePageRelation(page, systemId, menuId);
        int rows = pageMapper.updatePage(page);
        savePageRelation(page.getPageId(), systemId, menuId);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<Page> list) {
        return list == null || list.isEmpty() ? 0 : pageMapper.batchUpdate(list);
    }

    /**
     * 批量新增系统、菜单和页面关联。
     *
     * @param relations 页面关联集合
     * @return 影响行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchInsertPageRelations(List<MenuPage> relations) {
        return relations == null || relations.isEmpty() ? 0 : menuPageMapper.batchInsert(relations);
    }

    /**
     * 将指定页面子树关联到目标系统菜单，不新增页面、按钮和列数据。
     *
     * @param pageId 来源页面标识
     * @param sourceSystemId 来源系统标识
     * @param targetSystemId 目标系统标识
     * @param targetMenuId 目标菜单标识
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyPageToMenu(Long pageId, Long sourceSystemId, Long targetSystemId,
                               Long targetMenuId) {
        MenuPage sourceRelation = menuPageMapper.selectBySystemAndPage(sourceSystemId, pageId);
        if (sourceRelation == null) {
            throw new ServiceException("来源页面不属于当前系统");
        }
        List<Long> validMenuIds = systemMenuMapper.selectMenuIdsBySystemAndMenuIds(
                targetSystemId, Collections.singletonList(targetMenuId));
        if (validMenuIds == null || validMenuIds.isEmpty()) {
            throw new ServiceException("目标菜单不属于目标系统");
        }

        List<Page> sourceMenuPages = pageMapper.selectPageOptions(sourceSystemId, sourceRelation.getMenuId());
        Map<Long, List<Page>> childrenByParent = sourceMenuPages.stream()
                .collect(Collectors.groupingBy(page -> Objects.requireNonNullElse(page.getParentId(), 0L)));
        Map<Long, Page> sourcePageMap = sourceMenuPages.stream()
                .collect(Collectors.toMap(Page::getPageId, Function.identity()));
        if (!sourcePageMap.containsKey(pageId)) {
            throw new ServiceException("来源页面不存在");
        }
        List<Long> sourcePageIds = new ArrayList<>();
        collectPageSubtree(pageId, sourcePageMap, childrenByParent, new HashSet<>(), sourcePageIds);
        List<MenuPage> targetRelations = sourcePageIds.stream()
                .map(sourcePageId -> {
                    MenuPage target = new MenuPage();
                    target.setSystemId(targetSystemId);
                    target.setMenuId(targetMenuId);
                    target.setPageId(sourcePageId);
                    return target;
                })
                .toList();
        batchInsertPageRelations(targetRelations);
    }

    /**
     * 按父子顺序收集页面子树，避免异常循环关系导致重复复制。
     *
     * @param pageId 当前页面标识
     * @param sourcePageMap 来源页面索引
     * @param childrenByParent 子页面索引
     * @param visited 已访问页面标识
     * @param result 页面标识收集结果
     */
    private void collectPageSubtree(Long pageId, Map<Long, Page> sourcePageMap,
                                    Map<Long, List<Page>> childrenByParent, Set<Long> visited, List<Long> result) {
        if (!visited.add(pageId) || !sourcePageMap.containsKey(pageId)) {
            return;
        }
        result.add(pageId);
        childrenByParent.getOrDefault(pageId, List.of()).stream()
                .sorted(Comparator.comparing(Page::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Page::getPageId))
                .forEach(child -> collectPageSubtree(child.getPageId(), sourcePageMap,
                        childrenByParent, visited, result));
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
        pageBtnMapper.deleteByPageIds(pageIds);
        menuPageMapper.deleteByPageIds(pageIds);
        columnMapper.deleteByPageIds(pageIds);
        return pageMapper.deletePageByIds(pageIds);
    }

    /**
     * 校验系统、菜单和父页面关系。
     *
     * @param page 页面信息
     * @param systemId 系统标识
     * @param menuId 菜单标识
     */
    private void validatePageRelation(Page page, Long systemId, Long menuId) {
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
        MenuPage parentRelation = menuPageMapper.selectBySystemAndPage(systemId, parentId);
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
        MenuPage previousRelation = menuPageMapper.selectBySystemAndPage(systemId, pageId);
        if (previousRelation != null && !Objects.equals(previousRelation.getMenuId(), menuId)) {
            roleColumnMapper.deleteBySystemAndPage(systemId, pageId);
            roleBtnMapper.deleteBySystemAndPage(systemId, pageId);
            rolePageMapper.deleteBySystemAndPage(systemId, pageId);
            pageBtnMapper.deleteBySystemAndPage(systemId, pageId);
        }
        menuPageMapper.deleteBySystemAndPage(systemId, pageId);
        MenuPage relation = new MenuPage();
        relation.setSystemId(systemId);
        relation.setMenuId(menuId);
        relation.setPageId(pageId);
        menuPageMapper.batchInsert(Collections.singletonList(relation));
    }
}
