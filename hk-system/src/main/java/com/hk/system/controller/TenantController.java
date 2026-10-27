package com.hk.system.controller;

import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.TenantConvert;
import com.hk.system.domain.Tenant;
import com.hk.system.domain.dto.TenantDTO;
import com.hk.system.service.ITenantService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 租户管理接口。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
@RestController
@RequestMapping("/tenant")
public class TenantController extends BaseController {

    /**
     * 租户管理服务。
     */
    @Resource
    private ITenantService tenantService;

    /**
     * 租户数据对象转换器。
     */
    @Resource
    private TenantConvert tenantConvert;

    /**
     * 查询租户列表。
     *
     * @param query 查询条件
     * @return 分页租户列表
     */
    @GetMapping("/list")
    public TableDataInfo list(TenantDTO query) {
        Tenant tenant = tenantConvert.toEntity(query);
        startPage();
        List<Tenant> list = tenantService.selectTenantList(tenant);
        return getDataTable(list);
    }

    /**
     * 分页查询租户下拉选项。
     *
     * @param query   租户查询条件
     * @param pageNum 页码
     * @return 租户下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult<?> options(TenantDTO query, @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Tenant> list = tenantService.selectTenantList(tenantConvert.toEntity(query));
        return success(getLabelValuePage(list, currentPage, item ->
                new LabelValue<>(item.getTenantName() + "（" + item.getTenantCode() + "）", item.getTenantId())));
    }

    /**
     * 查询当前用户可访问租户。
     *
     * @return 可访问租户列表
     */
    @GetMapping("/accessible")
    public AjaxResult<?> accessible() {
        return success(tenantService.selectAccessibleTenants(SecurityUtils.getUserId()));
    }

    /**
     * 查询租户详情。
     *
     * @param tenantId 租户标识
     * @return 租户详情
     */
    @GetMapping("/getInfo/{tenantId}")
    public AjaxResult<?> getInfo(@PathVariable Long tenantId) {
        return success(tenantService.getById(tenantId));
    }

    /**
     * 新增租户。
     *
     * @param request 租户信息
     * @return 操作结果
     */
    @Log(title = "租户管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody TenantDTO request) {
        Tenant tenant = tenantConvert.toEntity(request);
        if (!tenantService.checkTenantCodeUnique(tenant.getTenantCode())) {
            return error("新增租户失败，租户编码已存在");
        }
        if (!tenantService.checkDataSourceKeyUnique(tenant.getDataSourceKey())) {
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
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody TenantDTO request) {
        Tenant tenant = tenantConvert.toEntity(request);
        Tenant original = tenant.getTenantId() == null ? null
                : tenantService.getById(tenant.getTenantId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getTenantCode(), tenant.getTenantCode())
                && !tenantService.checkTenantCodeUnique(tenant.getTenantCode())) {
            return error("修改租户失败，租户编码已存在");
        }
        if (!Objects.equals(original.getDataSourceKey(), tenant.getDataSourceKey())
                && !tenantService.checkDataSourceKeyUnique(tenant.getDataSourceKey())) {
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
    @DeleteMapping("/remove/{tenantIds}")
    public AjaxResult<?> remove(@PathVariable Long[] tenantIds) {
        return toAjax(tenantService.deleteTenantByIds(tenantIds));
    }
}
