package com.hk.system.organization.service.impl;

import com.hk.system.api.organization.domain.dto.DeptDTO;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.text.Convert;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.organization.domain.vo.DeptVO;
import com.hk.system.organization.domain.Dept;
import com.hk.system.permission.domain.Role;
import com.hk.system.resource.domain.vo.TreeSelect;
import com.hk.system.organization.mapper.DeptMapper;
import com.hk.system.permission.mapper.RoleMapper;
import com.hk.system.organization.service.IDeptService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门管理 服务实现
 *
 * @author hk
 * @date 2026-10-15 17:07:00
 */
@Service
public class DeptServiceImpl extends BaseServiceImpl<DeptMapper, Dept, DeptVO> implements IDeptService {
    @Resource
    private DeptMapper deptMapper;

    @Resource
    private RoleMapper roleMapper;

    /**
     * 查询部门管理数据
     *
     * @param dept 部门信息
     * @return 部门信息集合
     */
    @Override
    public List<Dept> selectDeptList(DeptDTO dept) {
        return queryWithDataPermission(dept != null && dept.isSkipDataPermission(), "selectDeptList",
                () -> deptMapper.selectDeptList(dept));
    }

    /**
     * 查询部门树结构信息
     *
     * @param dept 部门信息
     * @return 部门树信息集合
     */
    @Override
    public List<TreeSelect> selectDeptTreeList(DeptDTO dept) {
        List<Dept> depts = deptMapper.selectDeptList(dept);
        return buildDeptTreeSelect(depts);
    }

    /**
     * 构建前端所需要树结构
     *
     * @param depts 部门列表
     * @return 树结构列表
     */
    @Override
    public List<Dept> buildDeptTree(List<Dept> depts) {
        List<Dept> returnList = new ArrayList<>();
        List<Long> tempList = depts.stream().map(Dept::getId).collect(Collectors.toList());
        for (Dept dept : depts) {
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(dept.getParentId())) {
                recursionFn(depts, dept);
                returnList.add(dept);
            }
        }
        if (returnList.isEmpty()) {
            returnList = depts;
        }
        return returnList;
    }

    /**
     * 构建前端所需要下拉树结构
     *
     * @param depts 部门列表
     * @return 下拉树结构列表
     */
    @Override
    public List<TreeSelect> buildDeptTreeSelect(List<Dept> depts) {
        List<Long> ids = depts.stream().map(Dept::getId).toList();
        return depts.stream()
                .filter(dept -> !ids.contains(dept.getParentId()))
                .map(dept -> buildDeptTreeNode(dept, depts))
                .toList();
    }

    /**
     * 根据角色ID查询部门树信息
     *
     * @param roleId 角色ID
     * @return 选中部门列表
     */
    @Override
    public List<Long> selectDeptListByRoleId(Long roleId) {
        Role role = roleMapper.selectRoleById(roleId);
        return deptMapper.selectDeptListByRoleId(roleId, role.isDeptCheckStrictly());
    }

    /**
     * 根据部门ID查询信息
     *
     * @param deptId 部门ID
     * @return 部门信息
     */
    @Override
    public Dept selectDeptById(Long deptId) {
        return deptMapper.selectById(deptId);
    }

    /**
     * 根据ID查询所有子部门（正常状态）
     *
     * @param deptId 部门ID
     * @return 子部门数
     */
    @Override
    public int selectNormalChildrenDeptById(Long deptId) {
        return deptMapper.selectNormalChildrenDeptById(deptId);
    }

    /**
     * 是否存在子节点
     *
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public boolean hasChildByDeptId(Long deptId) {
        int result = deptMapper.hasChildByDeptId(deptId);
        return result > 0;
    }

    /**
     * 查询部门是否存在用户
     *
     * @param deptId 部门ID
     * @return 结果 true 存在 false 不存在
     */
    @Override
    public boolean checkDeptExistUser(Long deptId) {
        int result = deptMapper.checkDeptExistUser(deptId);
        return result > 0;
    }

    /**
     * 仅根据部门名称、父节点标识校验唯一性，不排除当前记录。
     *
     * @param deptName 部门名称
     * @param parentId 父节点标识
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkDeptNameUnique(String deptName, Long parentId) {
        return deptMapper.checkDeptNameUnique(deptName, parentId == null ? UserConstants.DEPT_ROOT_ID : parentId) == null;
    }

    /**
     * 校验部门是否有数据权限
     *
     * @param deptId 部门id
     */
    @Override
    public void checkDeptDataScope(Long deptId) {
        if (!SecurityUtils.isAdmin() && StringUtils.isNotNull(deptId)) {
            DeptDTO dept = new DeptDTO();
            dept.setId(deptId);
            List<Dept> depts = SpringUtils.getAopProxy(this).selectDeptList(dept);
            if (StringUtils.isEmpty(depts)) {
                throw new ServiceException("没有权限访问部门数据！");
            }
        }
    }

    /**
     * 新增部门，顶级节点直接保存，子节点必须具有正常启用的父部门。
     *
     * @param dept 部门信息
     * @return 结果
     * @throws ServiceException 指定父部门不存在或已停用时抛出
     */
    @Override
    public int insertDept(Dept dept) {
        if (dept.getParentId() == null) {
            dept.setParentId(UserConstants.DEPT_ROOT_ID);
        }
        if (UserConstants.DEPT_ROOT_ID.equals(dept.getParentId())) {
            dept.setAncestors(UserConstants.DEPT_ROOT_ID.toString());
        } else {
            Dept info = deptMapper.selectById(dept.getParentId());
            if (info == null) {
                throw new ServiceException("上级部门不存在，请重新选择");
            }
            if (!CommonStatus.ENABLED.getCode().equals(info.getStatus())) {
                throw new ServiceException("部门停用，不允许新增");
            }
            dept.setAncestors(info.getAncestors() + "," + dept.getParentId());
        }
        return deptMapper.insert(dept);
    }

    /**
     * 修改保存部门信息
     *
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateDept(Dept dept) {
        Dept newParentDept = deptMapper.selectById(dept.getParentId());
        Dept oldDept = deptMapper.selectById(dept.getId());
        if (StringUtils.isNotNull(newParentDept) && StringUtils.isNotNull(oldDept)) {
            String newAncestors = newParentDept.getAncestors() + "," + newParentDept.getId();
            String oldAncestors = oldDept.getAncestors();
            dept.setAncestors(newAncestors);
            updateDeptChildren(dept.getId(), newAncestors, oldAncestors);
        }
        int result = deptMapper.updateById(dept);
        if (CommonStatus.ENABLED.getCode().equals(dept.getStatus()) && StringUtils.isNotEmpty(dept.getAncestors())
                && !StringUtils.equals("0", dept.getAncestors())) {
            /**
             * 启用部门时同步启用其所有上级部门。
             */
            String ancestors = dept.getAncestors();
            Long[] deptIds = Convert.toLongArray(ancestors);
            deptMapper.updateDeptStatusNormal(deptIds);
        }
        return result;
    }

    /**
     * 修改子元素关系
     *
     * @param deptId       被修改的部门ID
     * @param newAncestors 新的父ID集合
     * @param oldAncestors 旧的父ID集合
     */
    public void updateDeptChildren(Long deptId, String newAncestors, String oldAncestors) {
        List<Dept> children = deptMapper.selectChildrenDeptById(deptId);
        for (Dept child : children) {
            child.setAncestors(child.getAncestors().replaceFirst(oldAncestors, newAncestors));
        }
        if (children.size() > 0) {
            deptMapper.updateDeptChildren(children);
        }
    }

    /**
     * 保存部门排序
     *
     * @param deptIds   部门ID数组
     * @param orderNums 排序数组
     */
    @Override
    @Transactional
    public void updateDeptSort(String[] deptIds, String[] orderNums) {
        try {
            for (int i = 0; i < deptIds.length; i++) {
                Dept dept = new Dept();
                dept.setId(Convert.toLong(deptIds[i]));
                dept.setOrderNum(Convert.toInt(orderNums[i]));
                deptMapper.updateDeptSort(dept);
            }
        } catch (Exception e) {
            throw new ServiceException("保存排序异常，请联系管理员");
        }
    }

    /**
     * 删除部门管理信息
     *
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteDeptById(Long deptId) {
        return deptMapper.deleteDeptById(deptId);
    }

    /**
     * 递归列表
     */
    private void recursionFn(List<Dept> list, Dept t) {
        // 得到子节点列表
        List<Dept> childList = getChildList(list, t);
        for (Dept tChild : childList) {
            if (!getChildList(list, tChild).isEmpty()) {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<Dept> getChildList(List<Dept> list, Dept t) {
        List<Dept> tlist = new ArrayList<>();
        Iterator<Dept> it = list.iterator();
        while (it.hasNext()) {
            Dept n = (Dept) it.next();
            if (StringUtils.isNotNull(n.getParentId()) && n.getParentId().longValue() == t.getId().longValue()) {
                tlist.add(n);
            }
        }
        return tlist;
    }

    private TreeSelect buildDeptTreeNode(Dept dept, List<Dept> depts) {
        TreeSelect node = new TreeSelect(dept);
        node.setChildren(depts.stream()
                .filter(child -> dept.getId().equals(child.getParentId()))
                .map(child -> buildDeptTreeNode(child, depts))
                .toList());
        return node;
    }


}
