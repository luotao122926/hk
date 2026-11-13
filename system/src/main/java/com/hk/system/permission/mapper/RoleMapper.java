package com.hk.system.permission.mapper;

import com.hk.system.api.permission.domain.dto.RoleDTO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.permission.domain.Role;
import com.hk.common.security.permission.model.PermissionResource;
import com.hk.system.permission.domain.dto.PermissionResourceQueryDTO;
import com.hk.system.permission.domain.vo.PermissionResourceContextVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色表 数据层
 *
 * @author hk
 * @date 2026-11-06 10:30:54
 */
public interface RoleMapper extends BatchMapper<Role> {

    /**
     * 批量查询当前平台内已授权且启用的系统。
     *
     * @param query 当前用户资源加载条件
     * @return 按序号及主键排序的系统资源
     */
    List<PermissionResource.SystemResource> selectPermissionSystems(@Param("query") PermissionResourceQueryDTO query);

    /**
     * 在已加载的有效系统集合内查询本级菜单授权及有效挂载。
     *
     * @param query 当前用户资源加载条件
     * @return 按系统及菜单顺序排列的菜单资源
     */
    List<PermissionResourceContextVO> selectPermissionMenus(@Param("query") PermissionResourceQueryDTO query);

    /**
     * 在已加载的菜单上下文内查询本级页面授权、有效挂载及列配置标志。
     *
     * @param query 当前用户资源加载条件
     * @return 按系统、菜单及页面顺序排列的页面资源
     */
    List<PermissionResourceContextVO> selectPermissionPages(@Param("query") PermissionResourceQueryDTO query);

    /**
     * 在已加载的页面上下文内查询本级按钮授权，不再查询上级资源与授权。
     *
     * @param query 当前用户资源加载条件
     * @return 按上下文及按钮顺序排列的按钮资源
     */
    List<PermissionResourceContextVO> selectPermissionButtons(@Param("query") PermissionResourceQueryDTO query);

    /**
     * 在已加载的页面上下文内查询本级列授权，不再查询上级资源与授权。
     *
     * @param query 当前用户资源加载条件
     * @return 按上下文及列顺序排列的列资源
     */
    List<PermissionResourceContextVO> selectPermissionColumns(@Param("query") PermissionResourceQueryDTO query);

    /**
     * 根据条件分页查询角色数据
     *
     * @param role 角色信息
     * @return 角色数据集合信息
     */
    List<Role> selectRoleList(RoleDTO role);

    /**
     * 根据角色ID集合查询角色数据
     *
     * @param roleIds 角色ID集合
     * @return 角色列表
     */
    List<Role> selectRoleListByIds(@Param("roleIds") List<Long> roleIds);

    /**
     * 根据用户ID查询角色
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Role> selectRolePermissionByUserId(Long userId);

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    List<Role> selectRoleAll();

    /**
     * 根据用户ID获取角色选择框列表
     *
     * @param userId 用户ID
     * @return 选中角色ID列表
     */
    List<Long> selectRoleListByUserId(Long userId);

    /**
     * 通过角色ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色对象信息
     */
    Role selectRoleById(Long roleId);

    /**
     * 根据用户ID查询角色
     *
     * @param userName 用户名
     * @return 角色列表
     */
    List<Role> selectRolesByUserName(String userName);

    /**
     * 校验角色名称是否唯一
     *
     * @param roleName 角色名称
     * @return 角色信息
     */
    Role checkRoleNameUnique(String roleName);

    /**
     * 校验角色权限是否唯一
     *
     * @param roleKey 角色权限
     * @return 角色信息
     */
    Role checkRoleKeyUnique(String roleKey);

    /**
     * 通过角色ID删除角色
     *
     * @param roleId 角色ID
     * @return 结果
     */
    int deleteRoleById(Long roleId);

    /**
     * 批量删除角色信息
     *
     * @param roleIds 需要删除的角色ID
     * @return 结果
     */
    int deleteRoleByIds(Long[] roleIds);
}
