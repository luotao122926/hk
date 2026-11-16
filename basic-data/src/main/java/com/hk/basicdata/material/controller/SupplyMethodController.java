package com.hk.basicdata.material.controller;

import com.hk.basicdata.material.domain.dto.SupplyMethodDTO;
import com.hk.basicdata.material.domain.vo.SupplyMethodVO;
import com.hk.basicdata.material.service.ISupplyMethodService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 物料供应方法管理接口。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
@RestController
@RequestMapping("/supplyMethod")
public class SupplyMethodController extends BaseController {

    @Resource
    private ISupplyMethodService service;

    /**
     * 分页查询物料供应方法。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody SupplyMethodDTO query) {
        startPage();
        List<SupplyMethodVO> rows = service.selectSupplyMethodList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询应用页面数据权限的详情。
     *
     * @param id 记录标识
     * @return 业务详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<SupplyMethodVO> getInfo(@PathVariable Long id) {
        SupplyMethodDTO query = new SupplyMethodDTO();
        query.setId(id);
        List<SupplyMethodVO> rows = service.selectSupplyMethodList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增物料供应方法，关联填充与字段校验由业务层统一执行。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "物料供应方法", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody SupplyMethodDTO dto) {
        return toAjax(service.insertSupplyMethod(dto));
    }

    /**
     * 更新物料供应方法。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "物料供应方法", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody SupplyMethodDTO dto) {
        return toAjax(service.updateSupplyMethod(dto));
    }

    /**
     * 删除指定物料供应方法。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "物料供应方法", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(service.removeBatchByIds(Arrays.asList(ids)));
    }
}


