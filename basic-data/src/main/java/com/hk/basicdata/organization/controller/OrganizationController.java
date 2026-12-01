package com.hk.basicdata.organization.controller;

import com.hk.basicdata.organization.convert.OrganizationConvert;
import com.hk.basicdata.api.domain.dto.OrganizationQueryApiDTO;
import com.hk.basicdata.api.domain.vo.OrganizationApiVO;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.organization.domain.dto.OrganizationDTO;
import com.hk.basicdata.organization.domain.vo.OrganizationVO;
import com.hk.basicdata.organization.service.IOrganizationService;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.web.annotation.ApiWhitelist;
import com.hk.common.security.auth.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 组织管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/organization")
public class OrganizationController extends BaseController {

    @Resource
    private IOrganizationService organizationService;

    @Resource
    private OrganizationConvert organizationConvert;

    /**
     * 分页查询组织信息。
     *
     * @param query 查询条件
     * @return 分页组织信息
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody OrganizationDTO query) {
        startPage();
        List<OrganizationVO> list = organizationService.selectOrganizationList(query);
        return getDataTable(list, list);
    }

    /**
     * 按类型返回完整组织列表，不进行数据权限过滤或分页。
     *
     * @param orgType 类型编码：GROUP、SUBSIDIARY、PRODUCTION_DEPARTMENT
     * @return 对应类型的组织列表
     */
    @GetMapping("/listByType")
    public AjaxResult<List<OrganizationVO>> listByType(@RequestParam String orgType) {
        return success(organizationService.selectOrganizationListByType(orgType));
    }

    /**
     * 查询组织层级树，不进行分页。
     *
     * @param query 查询条件
     * @return 具有下级组织集合的层级树
     */
    @PostMapping("/tree")
    public AjaxResult<List<OrganizationVO>> tree(@RequestBody OrganizationDTO query) {
        return success(organizationService.selectOrganizationTree(query));
    }

    /**
     * 查询可选组织。
     *
     * @return 可选组织列表
     */
    @GetMapping("/options")
    public AjaxResult<?> options() {
        return success(organizationService.selectOrganizationOptions());
    }

    /**
     * 查询统一格式的组织下拉选项。
     *
     * @return 组织下拉选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<?> labelValueOptions() {
        List<LabelValue<Long>> options = organizationService.selectOrganizationOptions().stream()
                .map(item -> new LabelValue<>(item.getOrgName(), item.getId()))
                .toList();
        return success(options);
    }

    /**
     * 分页查询以组织编码为值的组织选项。
     *
     * @param pageNum 页码
     * @return 组织名称及业务编码选项
     */
    @GetMapping("/codeLabelValueOptions")
    public AjaxResult<LabelValuePage<String>> codeLabelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Organization> rows = organizationService.list(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getOrgName() + "（" + row.getOrgCode() + "）", row.getOrgCode())));
    }

    /**
     * 查询组织详情。
     *
     * @param id 组织标识
     * @return 组织详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(organizationConvert.toVo(organizationService.getById(id)));
    }

    /**
     * 新增组织信息。
     *
     * @param dto 组织信息
     * @return 操作结果
     */
    @Log(title = "组织管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody OrganizationDTO dto) {
        Organization organization = organizationConvert.toEntity(dto);
        if (!organizationService.checkOrgCodeUnique(dto.getOrgCode())) {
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
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody OrganizationDTO dto) {
        Organization organization = organizationConvert.toEntity(dto);
        Organization original = dto.getId() == null ? null
                : organizationService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getOrgCode(), dto.getOrgCode())
                && !organizationService.checkOrgCodeUnique(dto.getOrgCode())) {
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
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(organizationService.deleteOrganizationByIds(ids));
    }
    /**
     * 按明确的编码集合提供跨服务公司快照。
     *
     * @param query 组织编码集合
     * @return 公司编码及名称快照
     */
    @PostMapping("/companySnapshots")
    public AjaxResult<List<OrganizationApiVO>> companySnapshots(@Validated @RequestBody OrganizationQueryApiDTO query) {
        return success(organizationService.selectCompanySnapshots(query));
    }
}
