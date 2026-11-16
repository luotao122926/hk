package com.hk.system.resource.service.impl;

import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.text.Convert;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.resource.convert.MenuConvert;
import com.hk.system.resource.domain.Menu;
import com.hk.system.resource.domain.MenuPage;
import com.hk.system.resource.domain.Page;
import com.hk.system.permission.domain.Role;
import com.hk.system.resource.domain.SystemMenu;
import com.hk.system.resource.domain.dto.MenuDTO;
import com.hk.system.resource.domain.vo.MenuVO;
import com.hk.system.resource.domain.vo.MetaVO;
import com.hk.system.resource.domain.vo.RouteNode;
import com.hk.system.resource.domain.vo.RouterVO;
import com.hk.system.permission.domain.vo.SystemResourceTree;
import com.hk.system.permission.domain.vo.SystemResourceTreeNode;
import com.hk.system.resource.domain.vo.TreeSelect;
import com.hk.system.resource.mapper.MenuMapper;
import com.hk.system.resource.mapper.MenuPageMapper;
import com.hk.system.resource.mapper.PageBtnMapper;
import com.hk.system.resource.mapper.PageMapper;
import com.hk.system.permission.mapper.RoleBtnMapper;
import com.hk.system.permission.mapper.RoleColumnMapper;
import com.hk.system.permission.mapper.RoleMapper;
import com.hk.system.permission.mapper.RoleMenuMapper;
import com.hk.system.permission.mapper.RolePageMapper;
import com.hk.system.resource.mapper.SystemMapper;
import com.hk.system.resource.mapper.SystemMenuMapper;
import com.hk.system.resource.service.IMenuService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单 业务层处理
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Service
public class MenuServiceImpl extends BaseServiceImpl<MenuMapper, Menu, MenuVO> implements IMenuService {
    public static final Long MENU_ROOT_ID = 0L;

    private static final Logger log = LoggerFactory.getLogger(MenuServiceImpl.class);

    /**
     * 同级菜单按序号升序排列，空序号置后，相同序号按主键保持稳定顺序。
     */
    private static final Comparator<Menu> MENU_ORDER = Comparator
            .comparing(Menu::getOrderNum, Comparator.nullsLast(Integer::compareTo))
            .thenComparing(Menu::getId);

    @Resource
    private MenuMapper menuMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private RoleMenuMapper roleMenuMapper;

    @Resource
    private RolePageMapper rolePageMapper;

    @Resource
    private RoleBtnMapper roleBtnMapper;

    @Resource
    private RoleColumnMapper roleColumnMapper;

    @Resource
    private SystemMenuMapper systemMenuMapper;

    @Resource
    private PageMapper pageMapper;

    @Resource
    private MenuPageMapper menuPageMapper;

    @Resource
    private PageBtnMapper pageBtnMapper;

    @Resource
    private SystemMapper systemMapper;

    @Resource
    private MenuConvert menuConvert;

    /**
     * 根据查询条件及当前页面列值权限查询菜单。
     *
     * @param query 菜单查询条件
     * @return 菜单列表
     */
    @Override
    public List<Menu> selectMenuList(MenuDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectMenuList",
                () -> menuMapper.selectMenuList(query));
    }

    /**
     * 查询菜单可绑定的页面资源树，仅展示页面及其子页面。
     *
     * @param menuId 菜单标识，新增菜单时可为空
     * @return 页面资源树及已关联节点
     */
    @Override
    public SystemResourceTree selectMenuPageResourceTree(Long menuId) {
        List<Page> pages = pageMapper.selectPageAll().stream()
                .sorted(Comparator.comparing(Page::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Page::getId))
                .toList();
        Map<Long, SystemResourceTreeNode> pageNodes = new LinkedHashMap<>();
        Map<Long, List<SystemResourceTreeNode>> childrenByParent = new HashMap<>();
        for (Page page : pages) {
            SystemResourceTreeNode node = new SystemResourceTreeNode(
                    "page:" + page.getId(), page.getPageName(), "C", false);
            pageNodes.put(page.getId(), node);
            childrenByParent.computeIfAbsent(
                            Objects.requireNonNullElse(page.getParentId(), MENU_ROOT_ID), key -> new ArrayList<>())
                    .add(node);
        }
        for (Map.Entry<Long, List<SystemResourceTreeNode>> entry : childrenByParent.entrySet()) {
            SystemResourceTreeNode parent = pageNodes.get(entry.getKey());
            if (parent != null) {
                parent.getChildren().addAll(entry.getValue());
            }
        }
        List<SystemResourceTreeNode> roots = new ArrayList<>();
        for (Page page : pages) {
            if (page.getParentId() == null || page.getParentId() == MENU_ROOT_ID || !pageNodes.containsKey(page.getParentId())) {
                SystemResourceTreeNode node = pageNodes.get(page.getId());
                if (node != null && !roots.contains(node)) {
                    roots.add(node);
                }
            }
        }
        MenuPage query = new MenuPage();
        query.setMenuId(menuId);
        List<String> checkedKeys = menuId == null ? new ArrayList<>() : menuPageMapper.selectMenuPageList(query).stream()
                .map(MenuPage::getPageId)
                .filter(pageNodes::containsKey)
                .map(pageId -> "page:" + pageId)
                .distinct()
                .toList();
        return new SystemResourceTree(roots, checkedKeys);
    }

    /**
     * 根据用户和系统查询组合路由节点。
     *
     * @param userId   用户标识
     * @param systemId 系统标识
     * @return 路由节点列表
     */
    @Override
    public List<RouteNode> selectRouteTreeByUserId(Long userId, Long systemId) {
        List<RouteNode> routes;
        if (SecurityUtils.isAdmin(userId)) {
            routes = menuMapper.selectRouteTreeAll(systemId);
        } else {
            routes = menuMapper.selectRouteTreeByUserId(userId, systemId);
        }
        return routes;
    }

    /**
     * 根据角色ID查询菜单树信息
     *
     * @param roleId 角色ID
     * @return 选中菜单列表
     */
    @Override
    public List<Long> selectMenuListByRoleId(Long roleId) {
        Role role = roleMapper.selectRoleById(roleId);
        return menuMapper.selectMenuListByRoleId(roleId, role.isMenuCheckStrictly());
    }

    /**
     * 构建前端路由所需要的菜单
     *
     * @param routes 路由节点列表
     * @return 路由列表
     */
    @Override
    public List<RouterVO> buildMenus(List<RouteNode> routes) {
        return buildMenus(routes, MENU_ROOT_ID);
    }

    /**
     * 递归构建指定父节点下的前端路由。
     *
     * @param routes   路由节点列表
     * @param parentId 父节点标识
     * @return 前端路由列表
     */
    private List<RouterVO> buildMenus(List<RouteNode> routes, Long parentId) {
        List<RouterVO> routers = new LinkedList<>();
        for (RouteNode route : routes.stream().filter(item -> parentId.equals(item.getParentId()))
                .sorted(Comparator.comparing(RouteNode::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(RouteNode::getNodeId)).toList()) {
            RouterVO router = new RouterVO();
            router.setHidden("1".equals(route.getVisible()));
            router.setName(getRouteName(route));
            router.setPath(getRouterPath(route));
            router.setComponent(getComponent(route));
            router.setQuery(route.getQuery());
            router.setMeta(new MetaVO(route.getTitle(), route.getIcon(), StringUtils.equals("1", route.getIsCache()), route.getPath()));
            List<RouteNode> children = routes.stream()
                    .filter(item -> route.getNodeId().equals(item.getParentId()))
                    .toList();
            if (StringUtils.isNotEmpty(children) && UserConstants.TYPE_DIR.equals(route.getNodeType())) {
                router.setAlwaysShow(true);
                router.setRedirect("noRedirect");
                router.setChildren(buildMenus(routes, route.getNodeId()));
            } else if (isMenuFrame(route)) {
                router.setMeta(null);
                List<RouterVO> childrenList = new ArrayList<>();
                RouterVO child = new RouterVO();
                child.setPath(route.getPath());
                child.setComponent(route.getComponent());
                child.setName(getRouteName(route.getRouteName(), route.getPath()));
                child.setMeta(new MetaVO(route.getTitle(), route.getIcon(), StringUtils.equals("1", route.getIsCache()), route.getPath()));
                child.setQuery(route.getQuery());
                childrenList.add(child);
                router.setChildren(childrenList);
            } else if (route.getParentId().intValue() == MENU_ROOT_ID && isInnerLink(route)) {
                router.setMeta(new MetaVO(route.getTitle(), route.getIcon()));
                router.setPath("/");
                List<RouterVO> childrenList = new ArrayList<>();
                RouterVO child = new RouterVO();
                String routerPath = innerLinkReplaceEach(route.getPath());
                child.setPath(routerPath);
                child.setComponent(UserConstants.INNER_LINK);
                child.setName(getRouteName(route.getRouteName(), routerPath));
                child.setMeta(new MetaVO(route.getTitle(), route.getIcon(), route.getPath()));
                childrenList.add(child);
                router.setChildren(childrenList);
            }
            routers.add(router);
        }
        return routers;
    }

    /**
     * 构建前端所需要树结构
     *
     * @param menus 菜单列表
     * @return 树结构列表
     */
    @Override
    public List<Menu> buildMenuTree(List<Menu> menus) {
        menus = menus.stream().sorted(MENU_ORDER).toList();
        List<Menu> returnList = new ArrayList<>();
        List<Long> tempList = menus.stream().map(Menu::getId).toList();
        for (Iterator<Menu> iterator = menus.iterator(); iterator.hasNext(); ) {
            Menu menu = (Menu) iterator.next();
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(menu.getParentId())) {
                recursionFn(menus, menu);
                returnList.add(menu);
            }
        }
        if (returnList.isEmpty()) {
            returnList = menus;
        }
        return returnList;
    }

    /**
     * 构建前端所需要下拉树结构
     *
     * @param menus 菜单列表
     * @return 下拉树结构列表
     */
    @Override
    public List<TreeSelect> buildMenuTreeSelect(List<Menu> menus) {
        List<Long> ids = menus.stream().map(Menu::getId).toList();
        return menus.stream()
                .filter(menu -> !ids.contains(menu.getParentId()))
                .sorted(MENU_ORDER)
                .map(menu -> buildMenuTreeNode(menu, menus))
                .toList();
    }

    /**
     * 根据菜单ID查询信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    @Override
    public Menu selectMenuById(Long menuId) {
        return menuMapper.selectById(menuId);
    }

    /**
     * 是否存在菜单子节点
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    @Override
    public boolean hasChildByMenuId(Long menuId) {
        int result = menuMapper.hasChildByMenuId(menuId);
        return result > 0;
    }

    /**
     * 查询菜单使用数量
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    @Override
    public boolean checkMenuExistRole(Long menuId) {
        int result = roleMenuMapper.checkMenuExistRole(menuId);
        return result > 0;
    }

    @Override
    public boolean checkMenuExistSystem(Long menuId) {
        return systemMenuMapper.countSystemMenuByMenuId(menuId) > 0 || pageMapper.countByMenuId(menuId) > 0;
    }

    /**
     * 新增保存菜单信息
     *
     * @param menu     菜单信息
     * @param createBy 创建者账号
     * @return 结果
     */
    @Override
    @Transactional
    public int insertMenu(MenuDTO menu, String createBy) {
        Menu entity = menuConvert.toEntity(menu);
        entity.setCreateBy(createBy);
        int rows = menuMapper.insert(entity);
        menu.setId(entity.getId());
        saveMenuSystem(menu);
        saveMenuPages(menu);
        return rows;
    }

    /**
     * 修改保存菜单信息
     *
     * @param menu     菜单信息
     * @param updateBy 更新者账号
     * @return 结果
     */
    @Override
    @Transactional
    public int updateMenu(MenuDTO menu, String updateBy) {
        Menu entity = menuConvert.toEntity(menu);
        entity.setUpdateBy(updateBy);
        int rows = menuMapper.updateById(entity);
        saveMenuSystem(menu);
        saveMenuPages(menu);
        return rows;
    }

    /**
     * 将指定菜单子树关联到目标系统，不新增菜单及其下级资源数据。
     *
     * @param menuId         来源菜单标识
     * @param sourceSystemId 来源系统标识
     * @param targetSystemId 目标系统标识
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyMenuRelations(Long menuId, Long sourceSystemId, Long targetSystemId) {
        if (Objects.equals(sourceSystemId, targetSystemId)) {
            throw new ServiceException("来源系统和目标系统不能相同");
        }
        if (systemMapper.selectById(sourceSystemId) == null || systemMapper.selectById(targetSystemId) == null) {
            throw new ServiceException("来源系统或目标系统不存在");
        }

        List<Menu> sourceMenus = menuMapper.selectMenuListBySystemId(sourceSystemId);
        Map<Long, Menu> sourceMenuMap = sourceMenus.stream()
                .collect(Collectors.toMap(Menu::getId, menu -> menu));
        if (!sourceMenuMap.containsKey(menuId)) {
            throw new ServiceException("来源菜单不属于当前系统");
        }

        Map<Long, List<Menu>> childrenByParent = sourceMenus.stream()
                .collect(Collectors.groupingBy(menu -> Objects.requireNonNullElse(menu.getParentId(), MENU_ROOT_ID)));
        List<Menu> menuSubtree = new ArrayList<>();
        collectMenuSubtree(menuId, sourceMenuMap, childrenByParent, new HashSet<>(), menuSubtree);

        Set<Long> targetMenuIds = new HashSet<>(systemMenuMapper.selectMenuListBySystemId(targetSystemId));
        List<SystemMenu> targetRelations = menuSubtree.stream()
                .filter(menu -> !targetMenuIds.contains(menu.getId()))
                .map(menu -> {
                    SystemMenu relation = new SystemMenu();
                    relation.setSystemId(targetSystemId);
                    relation.setMenuId(menu.getId());
                    return relation;
                })
                .toList();
        if (!targetRelations.isEmpty()) {
            systemMenuMapper.batchSystemMenu(targetRelations);
        }
    }

    /**
     * 按父子顺序收集菜单子树，避免异常循环关系导致重复复制。
     *
     * @param menuId           当前菜单标识
     * @param sourceMenuMap    来源菜单索引
     * @param childrenByParent 子菜单索引
     * @param visited          已访问菜单标识
     * @param result           收集结果
     */
    private void collectMenuSubtree(Long menuId, Map<Long, Menu> sourceMenuMap,
                                    Map<Long, List<Menu>> childrenByParent, Set<Long> visited, List<Menu> result) {
        if (!visited.add(menuId)) {
            return;
        }
        Menu menu = sourceMenuMap.get(menuId);
        if (menu == null) {
            return;
        }
        result.add(menu);
        childrenByParent.getOrDefault(menuId, List.of()).stream()
                .sorted(Comparator.comparing(Menu::getOrderNum, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Menu::getId))
                .forEach(child -> collectMenuSubtree(child.getId(), sourceMenuMap, childrenByParent, visited, result));
    }

    private void saveMenuSystem(MenuDTO menu) {
        if (menu == null || menu.getId() == null || menu.getSystemId() == null) {
            return;
        }
        systemMenuMapper.deleteSystemMenuBySystemIdAndMenuId(menu.getSystemId(), menu.getId());
        SystemMenu systemMenu = new SystemMenu();
        systemMenu.setSystemId(menu.getSystemId());
        systemMenu.setMenuId(menu.getId());
        systemMenuMapper.batchSystemMenu(List.of(systemMenu));
    }

    /**
     * 批量保存当前菜单的页面关联。
     *
     * @param menu 菜单请求信息
     */
    private void saveMenuPages(MenuDTO menu) {
        if (menu == null || menu.getId() == null || menu.getPageIds() == null) {
            return;
        }
        menuPageMapper.deleteByMenuId(menu.getId());
        Set<Long> validPageIds = pageMapper.selectPageAll().stream()
                .map(Page::getId)
                .collect(Collectors.toSet());
        List<MenuPage> relations = Arrays.stream(menu.getPageIds())
                .filter(Objects::nonNull)
                .filter(validPageIds::contains)
                .distinct()
                .map(pageId -> {
                    MenuPage relation = new MenuPage();
                    relation.setMenuId(menu.getId());
                    relation.setPageId(pageId);
                    return relation;
                })
                .toList();
        if (!relations.isEmpty()) {
            menuPageMapper.batchInsert(relations);
        }
    }

    /**
     * 保存菜单排序
     *
     * @param menuIds   菜单ID
     * @param orderNums 排序ID
     */
    @Override
    @Transactional
    public void updateMenuSort(String[] menuIds, String[] orderNums) {
        try {
            for (int i = 0; i < menuIds.length; i++) {
                Menu menu = new Menu();
                menu.setId(Convert.toLong(menuIds[i]));
                menu.setOrderNum(Convert.toInt(orderNums[i]));
                menuMapper.updateMenuSort(menu);
            }
        } catch (Exception e) {
            throw new ServiceException("保存排序异常，请联系管理员");
        }
    }

    /**
     * 删除菜单管理信息
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMenuById(Long menuId) {
        Long[] menuIds = {menuId};
        roleColumnMapper.deleteByMenuIds(menuIds);
        roleBtnMapper.deleteByMenuIds(menuIds);
        rolePageMapper.deleteByMenuIds(menuIds);
        roleMenuMapper.deleteByMenuIds(menuIds);
        pageBtnMapper.deleteByMenuIds(menuIds);
        menuPageMapper.deleteByMenuId(menuId);
        systemMenuMapper.deleteByMenuIds(menuIds);
        return menuMapper.deleteById(menuId);
    }

    /**
     * 仅根据菜单名称、父节点标识校验唯一性，不排除当前记录。
     *
     * @param menuName 菜单名称
     * @param parentId 父节点标识
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkMenuNameUnique(String menuName, Long parentId) {
        return menuMapper.checkMenuNameUnique(menuName, parentId) == null;
    }

    /**
     * 校验同级菜单路由地址是否唯一。
     *
     * @param path     路由地址
     * @param parentId 父菜单标识
     * @return 结果
     */
    @Override
    public boolean checkRoutePathUnique(String path, Long parentId) {
        return checkRoutePathUnique(path, parentId, null, null);
    }

    /**
     * 校验路由字段组合，移动菜单时仅按原字段组合跳过一次原记录。
     *
     * @param path             新路由地址
     * @param parentId         新父菜单标识
     * @param originalPath     原路由地址
     * @param originalParentId 原父菜单标识
     * @return 路由组合唯一时返回 true
     */
    @Override
    public boolean checkRoutePathUnique(String path, Long parentId, String originalPath, Long originalParentId) {
        List<Menu> sysMenuList = menuMapper.selectMenusByPath(path);
        boolean skippedOriginal = false;
        for (Menu sysMenu : sysMenuList) {
            if (!skippedOriginal && originalPath != null
                    && StringUtils.equalsAnyIgnoreCase(originalPath, sysMenu.getPath())
                    && Objects.equals(originalParentId, sysMenu.getParentId())) {
                skippedOriginal = true;
                continue;
            }
            Long dbParentId = sysMenu.getParentId();
            String dbPath = sysMenu.getPath();
            if (StringUtils.equalsAnyIgnoreCase(path, dbPath) && Objects.equals(parentId, dbParentId)) {
                log.warn("[同级路由冲突] 同级下已存在相同路由路径 '{}'，冲突菜单：{}", dbPath, sysMenu.getMenuName());
                return UserConstants.NOT_UNIQUE;
            } else if (StringUtils.equalsAnyIgnoreCase(path, dbPath) && Objects.equals(parentId, MENU_ROOT_ID)) {
                log.warn("[根目录路由冲突] 根目录下路由 '{}' 必须唯一，已被菜单 '{}' 占用", path, sysMenu.getMenuName());
                return UserConstants.NOT_UNIQUE;
            }
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 获取路由名称
     *
     * @param route 路由节点
     * @return 路由名称
     */
    public String getRouteName(RouteNode route) {
        // 非外链并且是一级目录（类型为目录）
        if (isMenuFrame(route)) {
            return StringUtils.EMPTY;
        }
        return getRouteName(route.getRouteName(), route.getPath());
    }

    /**
     * 获取路由名称，如没有配置路由名称则取路由地址
     *
     * @param name 路由名称
     * @param path 路由地址
     * @return 路由名称（驼峰格式）
     */
    public String getRouteName(String name, String path) {
        String routerName = StringUtils.isNotEmpty(name) ? name : path;
        return StringUtils.capitalize(routerName);
    }

    /**
     * 获取路由地址
     *
     * @param route 路由节点
     * @return 路由地址
     */
    public String getRouterPath(RouteNode route) {
        String routerPath = route.getPath();
        // 内链打开外网方式
        if (route.getParentId().intValue() != MENU_ROOT_ID && isInnerLink(route)) {
            routerPath = innerLinkReplaceEach(routerPath);
        }
        // 非外链并且是一级目录（类型为目录）
        if (MENU_ROOT_ID == route.getParentId().intValue() && UserConstants.TYPE_DIR.equals(route.getNodeType())
                && UserConstants.NO_FRAME.equals(route.getIsFrame())) {
            routerPath = "/" + route.getPath();
        }
        // 非外链并且是一级目录（类型为菜单）
        else if (isMenuFrame(route)) {
            routerPath = "/";
        }
        return routerPath;
    }

    /**
     * 获取组件信息
     *
     * @param route 路由节点
     * @return 组件信息
     */
    public String getComponent(RouteNode route) {
        String component = UserConstants.LAYOUT;
        if (StringUtils.isNotEmpty(route.getComponent()) && !isMenuFrame(route)) {
            component = route.getComponent();
        } else if (StringUtils.isEmpty(route.getComponent()) && route.getParentId().intValue() != MENU_ROOT_ID && isInnerLink(route)) {
            component = UserConstants.INNER_LINK;
        } else if (StringUtils.isEmpty(route.getComponent()) && isParentView(route)) {
            component = UserConstants.PARENT_VIEW;
        }
        return component;
    }

    /**
     * 是否为菜单内部跳转
     *
     * @param route 路由节点
     * @return 结果
     */
    public boolean isMenuFrame(RouteNode route) {
        return route.getParentId().intValue() == MENU_ROOT_ID && UserConstants.TYPE_MENU.equals(route.getNodeType())
                && route.getIsFrame().equals(UserConstants.NO_FRAME);
    }

    /**
     * 是否为parent_view组件
     *
     * @param route 路由节点
     * @return 结果
     */
    public boolean isParentView(RouteNode route) {
        return route.getParentId().intValue() != MENU_ROOT_ID && UserConstants.TYPE_DIR.equals(route.getNodeType());
    }

    /**
     * 是否为内链组件
     *
     * @param route 路由节点
     * @return 结果
     */
    public boolean isInnerLink(RouteNode route) {
        return route.getIsFrame().equals(UserConstants.NO_FRAME) && StringUtils.ishttp(route.getPath());
    }

    /**
     * 根据父节点的ID获取所有子节点
     *
     * @param list     分类表
     * @param parentId 传入的父节点ID
     * @return 子菜单列表
     */
    public List<Menu> getChildPerms(List<Menu> list, long parentId) {
        List<Menu> returnList = new ArrayList<>();
        for (Iterator<Menu> iterator = list.iterator(); iterator.hasNext(); ) {
            Menu t = (Menu) iterator.next();
            // 一、根据传入的某个父节点ID,遍历该父节点的所有子节点
            if (t.getParentId() == parentId) {
                recursionFn(list, t);
                returnList.add(t);
            }
        }
        returnList.sort(MENU_ORDER);
        return returnList;
    }

    /**
     * 递归列表
     *
     * @param list 分类表
     * @param t    子节点
     */
    private void recursionFn(List<Menu> list, Menu t) {
        // 得到子节点列表
        List<Menu> childList = getChildList(list, t);
        for (Menu tChild : childList) {
            if (!getChildList(list, tChild).isEmpty()) {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<Menu> getChildList(List<Menu> list, Menu t) {
        List<Menu> tlist = new ArrayList<>();
        Iterator<Menu> it = list.iterator();
        while (it.hasNext()) {
            Menu n = (Menu) it.next();
            if (n.getParentId().longValue() == t.getId().longValue()) {
                tlist.add(n);
            }
        }
        tlist.sort(MENU_ORDER);
        return tlist;
    }

    private TreeSelect buildMenuTreeNode(Menu menu, List<Menu> menus) {
        TreeSelect node = new TreeSelect(menu);
        node.setChildren(menus.stream()
                .filter(child -> menu.getId().equals(child.getParentId()))
                .sorted(MENU_ORDER)
                .map(child -> buildMenuTreeNode(child, menus))
                .toList());
        return node;
    }

    /**
     * 内链域名特殊字符替换
     *
     * @return 替换后的内链域名
     */
    public String innerLinkReplaceEach(String path) {
        return StringUtils.replaceEach(path, new String[]{Constants.HTTP, Constants.HTTPS, Constants.WWW, ".", ":"},
                new String[]{"", "", "", "/", "/"});
    }


}
