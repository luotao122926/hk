package com.hk.basicdata.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.basicdata.convert.OrganizationConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.dto.OrganizationDTO;
import com.hk.basicdata.service.IOrganizationService;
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
 * 组织信息管理接口。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
@RestController
@RequestMapping("/organization")
public class OrganizationController extends BaseController {

    /**
     * 组织信息服务。
     */
    @Resource
    private IOrganizationService organizationService;

    /**
     * 组织信息模型转换器。
     */
    @Resource
    private OrganizationConvert organizationConvert;

    /**
     * 分页查询组织信息。
     *
     * @param query 查询条件
     * @return 分页组织信息
     */
    @GetMapping("/list")
    public TableDataInfo list(OrganizationDTO query) {
        Organization organization = organizationConvert.toEntity(query);
        startPage();
        List<Organization> list = organizationService.selectOrganizationList(organization);
        return getDataTable(list, organizationConvert.toVoList(list));
    }

    /**
     * 查询可选组织。
     *
     * @return 可选组织列表
     */
    @GetMapping("/options")
    public AjaxResult options() {
        return success(organizationConvert.toVoList(organizationService.selectOrganizationOptions()));
    }

    /**
     * 查询统一格式的组织下拉选项。
     *
     * @return 组织下拉选项
     */
    @GetMapping("/options/label-value")
    public AjaxResult labelValueOptions() {
        List<LabelValue<Long>> options = organizationService.selectOrganizationOptions().stream()
                .map(item -> new LabelValue<>(item.getOrgName(), item.getId()))
                .toList();
        return success(options);
    }

    /**
     * 查询组织详情。
     *
     * @param id 组织标识
     * @return 组织详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(organizationConvert.toVo(organizationService.getById(id)));
    }

    /**
     * 新增组织信息。
     *
     * @param dto 组织信息
     * @return 操作结果
     */
    @Log(title = "组织管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody OrganizationDTO dto) {
        Organization organization = organizationConvert.toEntity(dto);
        if (!organizationService.checkOrgCodeUnique(organization)) {
            return error("新增组织'" + organization.getOrgName() + "'失败，组织代码已存在");
        }
        organizationService.validateParent(organization);
        organization.setCreateBy(SecurityUtils.getUsername());
        return toAjax(organizationService.save(organization));
    }

    /**
     * 修改组织信息。
     *
     * @param dto 组织信息
     * @return 操作结果
     */
    @Log(title = "组织管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody OrganizationDTO dto) {
        Organization organization = organizationConvert.toEntity(dto);
        if (!organizationService.checkOrgCodeUnique(organization)) {
            return error("修改组织'" + organization.getOrgName() + "'失败，组织代码已存在");
        }
        organizationService.validateParent(organization);
        organization.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(organizationService.updateById(organization));
    }

    /**
     * 批量删除组织信息。
     *
     * @param ids 组织标识数组
     * @return 操作结果
     */
    @Log(title = "组织管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(organizationService.deleteOrganizationByIds(ids));
    }
}
