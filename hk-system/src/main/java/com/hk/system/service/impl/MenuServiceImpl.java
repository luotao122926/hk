package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.text.Convert;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.Role;
import com.hk.system.domain.Menu;
import com.hk.system.domain.dto.MenuDTO;
import com.hk.system.convert.MenuConvert;
import com.hk.system.domain.SystemMenu;
import com.hk.system.domain.vo.MetaVO;
import com.hk.system.domain.vo.RouterVO;
import com.hk.system.domain.vo.TreeSelect;
import com.hk.system.mapper.*;
import com.hk.system.service.IMenuService;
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
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements IMenuService {
    public static final Long MENU_ROOT_ID = 0L;

    private static final Logger log = LoggerFactory.getLogger(MenuServiceImpl.class);

    @Resource
    private MenuMapper menuMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private RoleMenuMapper roleMenuMapper;

    @Resource
    private SystemMenuMapper systemMenuMapper;

    @Resource
    private PageMapper pageMapper;

    @Resource
    private SystemMapper systemMapper;

    @Resource
    private MenuConvert menuConvert;

    /**
     * 根据用户查询系统菜单列表
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    @Override
    public List<Menu> selectMenuList(Long userId) {
        return selectMenuList(new Menu(), userId);
    }

    /**
     * 查询系统菜单列表
     *
     * @param menu 菜单信息
     * @return 菜单列表
     */
    @Override
    public List<Menu> selectMenuList(Menu menu, Long userId) {
        List<Menu> menuList = null;
        // 管理员显示所有菜单信息
        if (SecurityUtils.isAdmin(userId)) {
            menuList = menuMapper.selectMenuList(menu);
        } else {
            menu.getParams().put("userId", userId);
            menuList = menuMapper.selectMenuListByUserId(menu);
        }
        return menuList;
    }

    /**
     * 根据用户ID查询菜单
     *
     * @param userId 用户名称
     * @return 菜单列表
     */
    @Override
    public List<Menu> selectMenuTreeByUserId(Long userId, Long systemId) {
        List<Menu> menus = null;
        if (SecurityUtils.isAdmin(userId)) {
            menus = menuMapper.selectMenuTreeAll(systemId);
        } else {
            menus = menuMapper.selectMenuTreeByUserId(userId, systemId);
        }
        return menus;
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
     * @param menus 菜单列表
     * @return 路由列表
     */
    @Override
    public List<RouterVO> buildMenus(List<Menu> menus) {
        return buildMenus(menus, MENU_ROOT_ID);
    }

    private List<RouterVO> buildMenus(List<Menu> menus, Long parentId) {
        List<RouterVO> routers = new LinkedList<RouterVO>();
        for (Menu menu : menus.stream().filter(item -> parentId.equals(item.getParentId())).toList()) {
            RouterVO router = new RouterVO();
            router.setHidden("1".equals(menu.getVisible()));
            router.setName(getRouteName(menu));
            router.setPath(getRouterPath(menu));
            router.setComponent(getComponent(menu));
            router.setQuery(menu.getQuery());
            router.setMeta(new MetaVO(menu.getMenuName(), menu.getIcon(), StringUtils.equals("1", menu.getIsCache()), menu.getPath()));
            List<Menu> cMenus = menus.stream()
                    .filter(item -> menu.getMenuId().equals(item.getParentId()))
                    .toList();
            if (StringUtils.isNotEmpty(cMenus) && UserConstants.TYPE_DIR.equals(menu.getMenuType())) {
                router.setAlwaysShow(true);
                router.setRedirect("noRedirect");
                router.setChildren(buildMenus(menus, menu.getMenuId()));
            } else if (isMenuFrame(menu)) {
                router.setMeta(null);
                List<RouterVO> childrenList = new ArrayList<RouterVO>();
                RouterVO children = new RouterVO();
                children.setPath(menu.getPath());
                children.setComponent(menu.getComponent());
                children.setName(getRouteName(menu.getRouteName(), menu.getPath()));
                children.setMeta(new MetaVO(menu.getMenuName(), menu.getIcon(), StringUtils.equals("1", menu.getIsCache()), menu.getPath()));
                children.setQuery(menu.getQuery());
                childrenList.add(children);
                router.setChildren(childrenList);
            } else if (menu.getParentId().intValue() == MENU_ROOT_ID && isInnerLink(menu)) {
                router.setMeta(new MetaVO(menu.getMenuName(), menu.getIcon()));
                router.setPath("/");
                List<RouterVO> childrenList = new ArrayList<RouterVO>();
                RouterVO children = new RouterVO();
                String routerPath = innerLinkReplaceEach(menu.getPath());
                children.setPath(routerPath);
                children.setComponent(UserConstants.INNER_LINK);
                children.setName(getRouteName(menu.getRouteName(), routerPath));
                children.setMeta(new MetaVO(menu.getMenuName(), menu.getIcon(), menu.getPath()));
                childrenList.add(children);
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
        List<Menu> returnList = new ArrayList<Menu>();
        List<Long> tempList = menus.stream().map(Menu::getMenuId).toList();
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
        List<Long> ids = menus.stream().map(Menu::getMenuId).toList();
        return menus.stream()
                .filter(menu -> !ids.contains(menu.getParentId()))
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
        return menuMapper.selectMenuById(menuId);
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
     * @param menu 菜单信息
     * @param createBy 创建者账号
     * @return 结果
     */
    @Override
    @Transactional
    public int insertMenu(MenuDTO menu, String createBy) {
        Menu entity = menuConvert.toEntity(menu);
        entity.setCreateBy(createBy);
        int rows = menuMapper.insertMenu(entity);
        menu.setMenuId(entity.getMenuId());
        saveMenuSystem(menu);
        return rows;
    }

    /**
     * 修改保存菜单信息
     *
     * @param menu 菜单信息
     * @param updateBy 更新者账号
     * @return 结果
     */
    @Override
    @Transactional
    public int updateMenu(MenuDTO menu, String updateBy) {
        Menu entity = menuConvert.toEntity(menu);
        entity.setUpdateBy(updateBy);
        int rows = menuMapper.updateMenu(entity);
        saveMenuSystem(menu);
        return rows;
    }

    /**
     * 将指定菜单子树关联到目标系统，不新增菜单及其下级资源数据。
     *
     * @param menuId 来源菜单标识
     * @param sourceSystemId 来源系统标识
     * @param targetSystemId 目标系统标识
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyMenuRelations(Long menuId, Long sourceSystemId, Long targetSystemId) {
        if (Objects.equals(sourceSystemId, targetSystemId)) {
            throw new ServiceException("来源系统和目标系统不能相同");
        }
        if (systemMapper.selectSystemById(sourceSystemId) == null || systemMapper.selectSystemById(targetSystemId) == null) {
            throw new ServiceException("来源系统或目标系统不存在");
        }

        Menu menuQuery = new Menu();
        menuQuery.getParams().put("systemId", sourceSystemId);
        List<Menu> sourceMenus = menuMapper.selectMenuList(menuQuery);
        Map<Long, Menu> sourceMenuMap = sourceMenus.stream()
                .collect(Collectors.toMap(Menu::getMenuId, menu -> menu));
        if (!sourceMenuMap.containsKey(menuId)) {
            throw new ServiceException("来源菜单不属于当前系统");
        }

        Map<Long, List<Menu>> childrenByParent = sourceMenus.stream()
                .collect(Collectors.groupingBy(menu -> Objects.requireNonNullElse(menu.getParentId(), MENU_ROOT_ID)));
        List<Menu> menuSubtree = new ArrayList<>();
        collectMenuSubtree(menuId, sourceMenuMap, childrenByParent, new HashSet<>(), menuSubtree);

        Set<Long> targetMenuIds = new HashSet<>(systemMenuMapper.selectMenuListBySystemId(targetSystemId));
        List<SystemMenu> targetRelations = menuSubtree.stream()
                .filter(menu -> !targetMenuIds.contains(menu.getMenuId()))
                .map(menu -> {
                    SystemMenu relation = new SystemMenu();
                    relation.setSystemId(targetSystemId);
                    relation.setMenuId(menu.getMenuId());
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
     * @param menuId 当前菜单标识
     * @param sourceMenuMap 来源菜单索引
     * @param childrenByParent 子菜单索引
     * @param visited 已访问菜单标识
     * @param result 收集结果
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
                        .thenComparing(Menu::getMenuId))
                .forEach(child -> collectMenuSubtree(child.getMenuId(), sourceMenuMap, childrenByParent, visited, result));
    }

    private void saveMenuSystem(MenuDTO menu) {
        if (menu == null || menu.getMenuId() == null || menu.getSystemId() == null) {
            return;
        }
        systemMenuMapper.deleteSystemMenuBySystemIdAndMenuId(menu.getSystemId(), menu.getMenuId());
        SystemMenu systemMenu = new SystemMenu();
        systemMenu.setSystemId(menu.getSystemId());
        systemMenu.setMenuId(menu.getMenuId());
        systemMenuMapper.batchSystemMenu(List.of(systemMenu));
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
                menu.setMenuId(Convert.toLong(menuIds[i]));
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
    public int deleteMenuById(Long menuId) {
        return menuMapper.deleteMenuById(menuId);
    }

    /**
     * 校验菜单名称是否唯一
     *
     * @param menu 菜单信息
     * @return 结果
     */
    @Override
    public boolean checkMenuNameUnique(Menu menu) {
        Long menuId = StringUtils.isNull(menu.getMenuId()) ? -1L : menu.getMenuId();
        Menu info = menuMapper.checkMenuNameUnique(menu.getMenuName(), menu.getParentId());
        if (StringUtils.isNotNull(info) && info.getMenuId().longValue() != menuId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验路由名称是否唯一
     *
     * @param menu 菜单信息
     * @return 结果
     */
    @Override
    public boolean checkRouteConfigUnique(Menu menu) {
        Long menuId = StringUtils.isNull(menu.getMenuId()) ? -1L : menu.getMenuId();
        Long parentId = menu.getParentId();
        String path = menu.getPath();
        String routeName = StringUtils.isEmpty(menu.getRouteName()) ? path : menu.getRouteName();
        List<Menu> sysMenuList = menuMapper.selectMenusByPathOrRouteName(path, routeName);
        for (Menu sysMenu : sysMenuList) {
            if (sysMenu.getMenuId().longValue() != menuId.longValue()) {
                Long dbParentId = sysMenu.getParentId();
                String dbPath = sysMenu.getPath();
                String dbRouteName = StringUtils.isEmpty(sysMenu.getRouteName()) ? dbPath : sysMenu.getRouteName();
                if (StringUtils.equalsAnyIgnoreCase(path, dbPath) && parentId.longValue() == dbParentId.longValue()) {
                    log.warn("[同级路由冲突] 同级下已存在相同路由路径 '{}'，冲突菜单：{}", dbPath, sysMenu.getMenuName());
                    return UserConstants.NOT_UNIQUE;
                } else if (StringUtils.equalsAnyIgnoreCase(path, dbPath) && parentId.longValue() == MENU_ROOT_ID) {
                    log.warn("[根目录路由冲突] 根目录下路由 '{}' 必须唯一，已被菜单 '{}' 占用", path, sysMenu.getMenuName());
                    return UserConstants.NOT_UNIQUE;
                } else if (StringUtils.equalsAnyIgnoreCase(routeName, dbRouteName)) {
                    log.warn("[路由名称冲突] 路由名称 '{}' 需全局唯一，已被菜单 '{}' 使用", routeName, sysMenu.getMenuName());
                    return UserConstants.NOT_UNIQUE;
                }
            }
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 获取路由名称
     *
     * @param menu 菜单信息
     * @return 路由名称
     */
    public String getRouteName(Menu menu) {
        // 非外链并且是一级目录（类型为目录）
        if (isMenuFrame(menu)) {
            return StringUtils.EMPTY;
        }
        return getRouteName(menu.getRouteName(), menu.getPath());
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
     * @param menu 菜单信息
     * @return 路由地址
     */
    public String getRouterPath(Menu menu) {
        String routerPath = menu.getPath();
        // 内链打开外网方式
        if (menu.getParentId().intValue() != MENU_ROOT_ID && isInnerLink(menu)) {
            routerPath = innerLinkReplaceEach(routerPath);
        }
        // 非外链并且是一级目录（类型为目录）
        if (MENU_ROOT_ID == menu.getParentId().intValue() && UserConstants.TYPE_DIR.equals(menu.getMenuType())
                && UserConstants.NO_FRAME.equals(menu.getIsFrame())) {
            routerPath = "/" + menu.getPath();
        }
        // 非外链并且是一级目录（类型为菜单）
        else if (isMenuFrame(menu)) {
            routerPath = "/";
        }
        return routerPath;
    }

    /**
     * 获取组件信息
     *
     * @param menu 菜单信息
     * @return 组件信息
     */
    public String getComponent(Menu menu) {
        String component = UserConstants.LAYOUT;
        if (StringUtils.isNotEmpty(menu.getComponent()) && !isMenuFrame(menu)) {
            component = menu.getComponent();
        } else if (StringUtils.isEmpty(menu.getComponent()) && menu.getParentId().intValue() != MENU_ROOT_ID && isInnerLink(menu)) {
            component = UserConstants.INNER_LINK;
        } else if (StringUtils.isEmpty(menu.getComponent()) && isParentView(menu)) {
            component = UserConstants.PARENT_VIEW;
        }
        return component;
    }

    /**
     * 是否为菜单内部跳转
     *
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isMenuFrame(Menu menu) {
        return menu.getParentId().intValue() == MENU_ROOT_ID && UserConstants.TYPE_MENU.equals(menu.getMenuType())
                && menu.getIsFrame().equals(UserConstants.NO_FRAME);
    }

    /**
     * 是否为parent_view组件
     *
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isParentView(Menu menu) {
        return menu.getParentId().intValue() != MENU_ROOT_ID && UserConstants.TYPE_DIR.equals(menu.getMenuType());
    }

    /**
     * 是否为内链组件
     *
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isInnerLink(Menu menu) {
        return menu.getIsFrame().equals(UserConstants.NO_FRAME) && StringUtils.ishttp(menu.getPath());
    }

    /**
     * 根据父节点的ID获取所有子节点
     *
     * @param list     分类表
     * @param parentId 传入的父节点ID
     * @return String
     */
    public List<Menu> getChildPerms(List<Menu> list, long parentId) {
        List<Menu> returnList = new ArrayList<Menu>();
        for (Iterator<Menu> iterator = list.iterator(); iterator.hasNext(); ) {
            Menu t = (Menu) iterator.next();
            // 一、根据传入的某个父节点ID,遍历该父节点的所有子节点
            if (t.getParentId() == parentId) {
                recursionFn(list, t);
                returnList.add(t);
            }
        }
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
            if (hasChild(list, tChild)) {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<Menu> getChildList(List<Menu> list, Menu t) {
        List<Menu> tlist = new ArrayList<Menu>();
        Iterator<Menu> it = list.iterator();
        while (it.hasNext()) {
            Menu n = (Menu) it.next();
            if (n.getParentId().longValue() == t.getMenuId().longValue()) {
                tlist.add(n);
            }
        }
        return tlist;
    }

    private TreeSelect buildMenuTreeNode(Menu menu, List<Menu> menus) {
        TreeSelect node = new TreeSelect(menu);
        node.setChildren(menus.stream()
                .filter(child -> menu.getMenuId().equals(child.getParentId()))
                .map(child -> buildMenuTreeNode(child, menus))
                .toList());
        return node;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<Menu> list, Menu t) {
        return getChildList(list, t).size() > 0;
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
