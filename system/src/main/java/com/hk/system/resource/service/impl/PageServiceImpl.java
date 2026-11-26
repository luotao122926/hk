package com.hk.system.resource.service.impl;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.resource.domain.MenuPage;
import com.hk.system.resource.domain.Page;
import com.hk.system.resource.domain.dto.PageDTO;
import com.hk.system.resource.domain.vo.PageVO;
import com.hk.system.resource.mapper.ColumnMapper;
import com.hk.system.resource.mapper.MenuPageMapper;
import com.hk.system.resource.mapper.PageBtnMapper;
import com.hk.system.resource.mapper.PageMapper;
import com.hk.system.permission.mapper.RoleBtnMapper;
import com.hk.system.permission.mapper.RoleColumnMapper;
import com.hk.system.permission.mapper.RolePageMapper;
import com.hk.system.resource.mapper.SystemMenuMapper;
import com.hk.system.permission.service.IDataScopeService;
import com.hk.system.resource.service.IPageService;
import com.hk.system.resource.utils.PageSearchUtils;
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
public class PageServiceImpl extends BaseServiceImpl<PageMapper, Page, PageVO> implements IPageService {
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

    @Resource
    private IDataScopeService dataScopeService;

    @Override
    public List<Page> selectPageList(PageDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectPageList",
                () -> pageMapper.selectPageList(query));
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
    public Page selectPageById(Long pageId) {
        return pageMapper.selectById(pageId);
    }

    @Override
    public MenuPage selectPageRelation(Long pageId) {
        return menuPageMapper.selectByPageId(pageId);
    }

    @Override
    public int insertPage(Page page) {
        PageSearchUtils.populate(page);
        return pageMapper.insert(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertPageWithMenu(Page page, Long menuId) {
        PageSearchUtils.populate(page);
        validatePageRelation(page, menuId);
        int rows = pageMapper.insert(page);
        savePageRelation(page.getId(), menuId);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchInsert(List<Page> list) {
        if (list != null) {
            list.forEach(PageSearchUtils::populate);
        }
        return list == null || list.isEmpty() ? 0 : pageMapper.batchInsert(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePage(Page page) {
        PageSearchUtils.populate(page);
        int rows = pageMapper.updateById(page);
        dataScopeService.synchronizeMetadata(Set.of(page.getId()), Set.of());
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePageWithMenu(Page page, Long menuId) {
        PageSearchUtils.populate(page);
        validatePageRelation(page, menuId);
        int rows = pageMapper.updateById(page);
        dataScopeService.synchronizeMetadata(Set.of(page.getId()), Set.of());
        savePageRelation(page.getId(), menuId);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<Page> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        list.forEach(PageSearchUtils::populate);
        int rows = pageMapper.batchUpdate(list);
        dataScopeService.synchronizeMetadata(list.stream().map(Page::getId).collect(Collectors.toSet()), Set.of());
        return rows;
    }

    /**
     * 批量新增菜单和页面关联。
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
     * @param pageId         来源页面标识
     * @param sourceSystemId 来源系统标识
     * @param targetSystemId 目标系统标识
     * @param targetMenuId   目标菜单标识
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyPageToMenu(Long pageId, Long sourceSystemId, Long targetSystemId,
                               Long targetMenuId) {
        List<Long> sourceMenuIds = systemMenuMapper.selectMenuListBySystemId(sourceSystemId);
        MenuPage sourceRelation = sourceMenuIds == null || sourceMenuIds.isEmpty()
                ? null
                : menuPageMapper.selectByMenuIds(sourceMenuIds).stream()
                .filter(relation -> Objects.equals(pageId, relation.getPageId()))
                .findFirst()
                .orElse(null);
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
                .collect(Collectors.toMap(Page::getId, Function.identity()));
        if (!sourcePageMap.containsKey(pageId)) {
            throw new ServiceException("来源页面不存在");
        }
        List<Long> sourcePageIds = new ArrayList<>();
        collectPageSubtree(pageId, sourcePageMap, childrenByParent, new HashSet<>(), sourcePageIds);
        List<MenuPage> targetRelations = sourcePageIds.stream()
                .map(sourcePageId -> {
                    MenuPage target = new MenuPage();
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
     * @param pageId           当前页面标识
     * @param sourcePageMap    来源页面索引
     * @param childrenByParent 子页面索引
     * @param visited          已访问页面标识
     * @param result           页面标识收集结果
     */
    private void collectPageSubtree(Long pageId, Map<Long, Page> sourcePageMap,
                                    Map<Long, List<Page>> childrenByParent, Set<Long> visited, List<Long> result) {
        if (!visited.add(pageId) || !sourcePageMap.containsKey(pageId)) {
            return;
        }
        result.add(pageId);
        childrenByParent.getOrDefault(pageId, List.of()).stream()
                .sorted(Comparator.comparing(Page::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Page::getId))
                .forEach(child -> collectPageSubtree(child.getId(), sourcePageMap,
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
        dataScopeService.removePageReferences(pageIds);
        return pageMapper.deleteByIds(Arrays.asList(pageIds));
    }

    /**
     * 校验菜单和父页面关系。
     *
     * @param page   页面信息
     * @param menuId 菜单标识
     */
    private void validatePageRelation(Page page, Long menuId) {
        if (menuId == null) {
            throw new ServiceException("所属菜单不能为空");
        }
        Long parentId = page.getParentId();
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (page.getId() != null && page.getId().equals(parentId)) {
            throw new ServiceException("父页面不能选择当前页面");
        }
        boolean parentInMenu = menuPageMapper.selectByMenuIds(Collections.singletonList(menuId)).stream()
                .anyMatch(relation -> Objects.equals(parentId, relation.getPageId()));
        if (!parentInMenu) {
            throw new ServiceException("父页面不属于当前菜单");
        }
    }

    /**
     * 保存页面与菜单的全局关联。
     *
     * @param pageId 页面标识
     * @param menuId 菜单标识
     */
    private void savePageRelation(Long pageId, Long menuId) {
        if (pageId == null) {
            throw new ServiceException("页面保存失败，未生成页面标识");
        }
        MenuPage relation = new MenuPage();
        relation.setMenuId(menuId);
        relation.setPageId(pageId);
        menuPageMapper.batchInsert(Collections.singletonList(relation));
    }


}
