package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.SysTenant;
import com.hk.system.domain.dto.SysTenantDTO;
import com.hk.system.convert.SysTenantConvert;
import com.hk.system.service.ISysTenantService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 租户管理接口。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
@RestController
@RequestMapping("/tenant")
public class SysTenantController extends BaseController {

    /**
     * 租户管理服务。
     */
    @Resource
    private ISysTenantService tenantService;

    /**
     * 租户数据对象转换器。
     */
    @Resource
    private SysTenantConvert tenantConvert;

    /**
     * 查询租户列表。
     *
     * @param query 查询条件
     * @return 分页租户列表
     */
    @GetMapping("/list")
    public TableDataInfo list(SysTenantDTO query) {
        SysTenant tenant = tenantConvert.toEntity(query);
        startPage();
        List<SysTenant> list = tenantService.selectTenantList(tenant);
        return getDataTable(list);
    }

    /**
     * 查询当前用户可访问租户。
     *
     * @return 可访问租户列表
     */
    @GetMapping("/accessible")
    public AjaxResult accessible() {
        return success(tenantService.selectAccessibleTenants(SecurityUtils.getUserId()));
    }

    /**
     * 查询租户详情。
     *
     * @param tenantId 租户标识
     * @return 租户详情
     */
    @GetMapping("/{tenantId}")
    public AjaxResult getInfo(@PathVariable Long tenantId) {
        return success(tenantService.getById(tenantId));
    }

    /**
     * 新增租户。
     *
     * @param request 租户信息
     * @return 操作结果
     */
    @Log(title = "租户管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysTenantDTO request) {
        SysTenant tenant = tenantConvert.toEntity(request);
        if (!tenantService.checkTenantCodeUnique(tenant)) {
            return error("新增租户失败，租户编码已存在");
        }
        if (!tenantService.checkDataSourceKeyUnique(tenant)) {
            return error("新增租户失败，数据源键已绑定其他租户");
        }
        tenant.setCreateBy(SecurityUtils.getUsername());
        return toAjax(tenantService.save(tenant));
    }

    /**
     * 修改租户。
     *
     * @param request 租户信息
     * @return 操作结果
     */
    @Log(title = "租户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysTenantDTO request) {
        SysTenant tenant = tenantConvert.toEntity(request);
        if (!tenantService.checkTenantCodeUnique(tenant)) {
            return error("修改租户失败，租户编码已存在");
        }
        if (!tenantService.checkDataSourceKeyUnique(tenant)) {
            return error("修改租户失败，数据源键已绑定其他租户");
        }
        tenant.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(tenantService.updateById(tenant));
    }

    /**
     * 删除租户。
     *
     * @param tenantIds 租户标识数组
     * @return 操作结果
     */
    @Log(title = "租户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{tenantIds}")
    public AjaxResult remove(@PathVariable Long[] tenantIds) {
        return toAjax(tenantService.deleteTenantByIds(tenantIds));
    }
}
