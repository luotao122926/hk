package com.hk.system.controller;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.model.LabelValue;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.dto.DeptDTO;
import com.hk.system.convert.DeptConvert;
import com.hk.system.domain.Dept;
import com.hk.system.service.IDeptService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 部门信息
 *
 * @author hk
 */
@RestController
@RequestMapping("/dept")
public class DeptController extends BaseController {
    @Resource
    private IDeptService deptService;

    @Resource
    private DeptConvert deptConvert;

    /**
     * 获取部门列表
     */
    @GetMapping("/list")
    public TableDataInfo list(DeptDTO query) {
        Dept dept = deptConvert.toEntity(query);
        startPage();
        List<Dept> depts = deptService.selectDeptList(dept);
        return getDataTable(depts, deptConvert.toVoList(depts));
    }

    /**
     * 查询部门下拉树。
     *
     * @param query 部门查询条件
     * @return 部门下拉树
     */
    @GetMapping("/treeselect")
    public AjaxResult<?> treeselect(DeptDTO query) {
        return success(deptService.selectDeptTreeList(deptConvert.toEntity(query)));
    }

    /**
     * 分页查询部门下拉选项。
     *
     * @param query   部门查询条件
     * @param pageNum 页码
     * @return 部门下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult<?> options(DeptDTO query, @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Dept> list = deptService.selectDeptList(deptConvert.toEntity(query));
        return success(getLabelValuePage(list, currentPage,
                item -> new LabelValue<>(item.getDeptName(), item.getDeptId())));
    }

    /**
     * 查询部门列表（排除节点）
     */
    @GetMapping("/excludeChild/{deptId}")
    public AjaxResult<?> excludeChild(@PathVariable(required = false) Long deptId) {
        List<Dept> depts = deptService.selectDeptList(new Dept());
        depts.removeIf(d -> d.getDeptId().intValue() == deptId
                || ArrayUtils.contains(StringUtils.split(d.getAncestors(), ","), deptId + ""));
        return success(deptConvert.toVoList(depts));
    }

    /**
     * 根据部门编号获取详细信息
     */
    @GetMapping(value = "/getInfo/{deptId}")
    public AjaxResult<?> getInfo(@PathVariable Long deptId) {
        deptService.checkDeptDataScope(deptId);
        return success(deptConvert.toVo(deptService.selectDeptById(deptId)));
    }

    /**
     * 新增部门
     */
    @Log(title = "部门管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody DeptDTO request) {
        Dept dept = deptConvert.toEntity(request);
        if (dept.getParentId() == null) {
            dept.setParentId(UserConstants.DEPT_ROOT_ID);
        }
        if (!deptService.checkDeptNameUnique(dept.getDeptName(), dept.getParentId())) {
            return error("新增部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        dept.setCreateBy(SecurityUtils.getUsername());
        return toAjax(deptService.insertDept(dept));
    }

    /**
     * 修改部门
     */
    @Log(title = "部门管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody DeptDTO request) {
        Dept dept = deptConvert.toEntity(request);
        if (dept.getParentId() == null) {
            dept.setParentId(UserConstants.DEPT_ROOT_ID);
        }
        Long deptId = dept.getDeptId();
        deptService.checkDeptDataScope(deptId);
        Dept original = dept.getDeptId() == null ? null
                : deptService.getById(dept.getDeptId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if ((!Objects.equals(original.getDeptName(), dept.getDeptName()) || !Objects.equals(original.getParentId(), dept.getParentId()))
                && !deptService.checkDeptNameUnique(dept.getDeptName(), dept.getParentId())) {
            return error("修改部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        } else if (dept.getParentId().equals(deptId)) {
            return error("修改部门'" + dept.getDeptName() + "'失败，上级部门不能是自己");
        } else if (StringUtils.equals(CommonStatus.DISABLED.getCode(), dept.getStatus())
                && deptService.selectNormalChildrenDeptById(deptId) > 0) {
            return error("该部门包含未停用的子部门");
        }
        dept.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(deptService.updateDept(dept));
    }

    /**
     * 保存部门排序
     */
    @Log(title = "保存部门排序", businessType = BusinessType.UPDATE)
    @PutMapping("/updateSort")
    public AjaxResult<?> updateSort(@RequestBody Map<String, String> params) {
        String[] deptIds = params.get("deptIds").split(",");
        String[] orderNums = params.get("orderNums").split(",");
        deptService.updateDeptSort(deptIds, orderNums);
        return success();
    }

    /**
     * 删除部门
     */
    @Log(title = "部门管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{deptId}")
    public AjaxResult<?> remove(@PathVariable Long deptId) {
        if (deptService.hasChildByDeptId(deptId)) {
            return warn("存在下级部门，不允许删除");
        }
        if (deptService.checkDeptExistUser(deptId)) {
            return warn("部门存在用户，不允许删除");
        }
        deptService.checkDeptDataScope(deptId);
        return toAjax(deptService.deleteDeptById(deptId));
    }
}
