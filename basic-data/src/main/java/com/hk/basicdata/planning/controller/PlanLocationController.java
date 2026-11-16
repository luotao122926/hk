package com.hk.basicdata.planning.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.dto.PlanLocationDTO;
import com.hk.basicdata.planning.domain.vo.PlanLocationVO;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.planning.service.IPlanLocationService;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 计划地点管理接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@RestController
@RequestMapping("/planLocation")
public class PlanLocationController extends BaseController {

    @Resource
    private IPlanLocationService planLocationService;

    @Resource
    private OrganizationMapper organizationMapper;

    /**
     * 分页查询计划地点。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody PlanLocationDTO query) {
        startPage();
        List<PlanLocationVO> rows = planLocationService.selectPlanLocationList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的计划地点详情。
     *
     * @param id 计划地点标识
     * @return 地点详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<PlanLocationVO> getInfo(@PathVariable Long id) {
        PlanLocationDTO query = new PlanLocationDTO();
        query.setId(id);
        List<PlanLocationVO> rows = planLocationService.selectPlanLocationList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增计划地点。
     *
     * @param dto 计划地点数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "计划地点", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody PlanLocationDTO dto) {
        return toAjax(planLocationService.insertPlanLocation(dto));
    }

    /**
     * 修改计划地点。
     *
     * @param dto 计划地点数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "计划地点", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody PlanLocationDTO dto) {
        return toAjax(planLocationService.updatePlanLocation(dto));
    }

    /**
     * 删除计划地点。
     *
     * @param ids 地点标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "计划地点", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(planLocationService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 分页查询组织选项，选项值为组织编码。
     *
     * @param pageNum 页码
     * @return 每页十条的组织选项
     */
    @GetMapping("/orgOptions")
    public AjaxResult<LabelValuePage<String>> orgOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Organization> rows = organizationMapper.selectList(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getOrgName() + "（" + row.getOrgCode() + "）", row.getOrgCode())));
    }

    /**
     * 分页查询计划地点选项，选项值为地点编码。
     *
     * @param pageNum 页码
     * @return 每页十条的计划地点选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<String>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<PlanLocation> rows = planLocationService.list(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getLocationName() + "（" + row.getPlanLocationCode() + "）",
                        row.getPlanLocationCode())));
    }
}
