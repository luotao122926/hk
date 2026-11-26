package com.hk.mps.outsourcing.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.mps.outsourcing.domain.dto.OutsourcingCapacityDTO;
import com.hk.mps.outsourcing.domain.vo.OutsourcingCapacityVO;
import com.hk.mps.outsourcing.service.IOutsourcingCapacityService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 外协产能管理接口。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
@RestController
@RequestMapping("/outsourcingCapacity")
public class OutsourcingCapacityController extends BaseController {

    @Resource
    private IOutsourcingCapacityService outsourcingCapacityService;

    /**
     * 分页查询外协产能。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody OutsourcingCapacityDTO query) {
        startPage();
        List<OutsourcingCapacityVO> rows = outsourcingCapacityService.selectOutsourcingCapacityList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的外协产能详情。
     *
     * @param id 外协产能标识
     * @return 外协产能详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<OutsourcingCapacityVO> getInfo(@PathVariable Long id) {
        OutsourcingCapacityDTO query = new OutsourcingCapacityDTO();
        query.setId(id);
        List<OutsourcingCapacityVO> rows = outsourcingCapacityService.selectOutsourcingCapacityList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增外协产能。
     *
     * @param dto 外协产能数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "外协产能", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody OutsourcingCapacityDTO dto) {
        return toAjax(outsourcingCapacityService.insertOutsourcingCapacity(dto));
    }

    /**
     * 修改外协产能。
     *
     * @param dto 外协产能数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "外协产能", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody OutsourcingCapacityDTO dto) {
        return toAjax(outsourcingCapacityService.updateOutsourcingCapacity(dto));
    }

    /**
     * 删除外协产能。
     *
     * @param ids 外协产能标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "外协产能", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(outsourcingCapacityService.removeBatchByIds(Arrays.asList(ids)));
    }
}
