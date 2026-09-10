package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.Menu;
import com.hk.system.domain.dto.MenuDTO;
import com.hk.system.domain.vo.RouteNode;
import com.hk.system.domain.vo.RouterVO;
import com.hk.system.domain.vo.SystemResourceTree;
import com.hk.system.domain.vo.TreeSelect;

import java.util.List;

/**
 * 菜单 业务层
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
public interface IMenuService extends IService<Menu> {

    /**
     * 根据查询条件查询全部菜单，不限制当前用户权限。
     *
     * @param query 菜单查询条件
     * @return 菜单列表
     */
    List<Menu> selectMenuList(MenuDTO query);

    /**
     * 根据用户和系统查询组合路由树。
     *
     * @param userId   用户ID
     * @param systemId 系统标识
     * @return 路由节点列表
     */
    List<RouteNode> selectRouteTreeByUserId(Long userId, Long systemId);

    /**
     * 根据角色ID查询菜单树信息
     *
     * @param roleId 角色ID
     * @return 选中菜单列表
     */
    List<Long> selectMenuListByRoleId(Long roleId);

    /**
     * 构建前端路由所需要的菜单
     *
     * @param routes 路由节点列表
     * @return 路由列表
     */
    List<RouterVO> buildMenus(List<RouteNode> routes);

    /**
     * 构建菜单树。
     *
     * @param menus 菜单列表
     * @return 菜单树
     */
    List<Menu> buildMenuTree(List<Menu> menus);

    /**
     * 构建前端所需要树结构
     *
     * @param menus 菜单列表
     * @return 树结构列表
     */
    /**
     * 构建前端所需要下拉树结构
     *
     * @param menus 菜单列表
     * @return 下拉树结构列表
     */
    List<TreeSelect> buildMenuTreeSelect(List<Menu> menus);

    /**
     * 查询菜单可绑定的页面资源树。
     *
     * @param menuId 菜单标识，新增菜单时可为空
     * @return 页面与按钮资源树及已关联节点
     */
    SystemResourceTree selectMenuPageResourceTree(Long menuId);

    /**
     * 根据菜单ID查询信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    Menu selectMenuById(Long menuId);

    /**
     * 是否存在菜单子节点
     *
     * @param menuId 菜单ID
     * @return 结果 true 存在 false 不存在
     */
    boolean hasChildByMenuId(Long menuId);

    /**
     * 查询菜单是否存在角色
     *
     * @param menuId 菜单ID
     * @return 结果 true 存在 false 不存在
     */
    boolean checkMenuExistRole(Long menuId);

    /**
     * 菜单是否存在系统
     *
     * @param menuId 菜单ID
     * @return 结果 true 存在 false 不存在
     */
    boolean checkMenuExistSystem(Long menuId);

    /**
     * 新增保存菜单信息
     *
     * @param menu     菜单信息
     * @param createBy 创建者账号
     * @return 结果
     */
    int insertMenu(MenuDTO menu, String createBy);

    /**
     * 修改保存菜单信息
     *
     * @param menu     菜单信息
     * @param updateBy 更新者账号
     * @return 结果
     */
    int updateMenu(MenuDTO menu, String updateBy);

    /**
     * 将指定菜单子树关联到目标系统，不新增菜单及其下级资源数据。
     *
     * @param menuId         来源菜单标识
     * @param sourceSystemId 来源系统标识
     * @param targetSystemId 目标系统标识
     */
    void copyMenuRelations(Long menuId, Long sourceSystemId, Long targetSystemId);

    /**
     * 保存菜单排序
     *
     * @param menuIds   菜单ID
     * @param orderNums 排序ID
     */
    void updateMenuSort(String[] menuIds, String[] orderNums);

    /**
     * 删除菜单管理信息
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    int deleteMenuById(Long menuId);

    /**
     * 校验菜单名称是否唯一
     *
     * @param menu 菜单信息
     * @return 结果
     */
    boolean checkMenuNameUnique(Menu menu);

    /**
     * 校验同级菜单路由地址是否唯一。
     *
     * @param menu 菜单信息
     * @return 结果
     */
    boolean checkRoutePathUnique(Menu menu);
}
