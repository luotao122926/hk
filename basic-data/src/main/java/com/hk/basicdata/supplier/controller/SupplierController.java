package com.hk.basicdata.supplier.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.supplier.domain.Supplier;
import com.hk.basicdata.supplier.domain.dto.SupplierDTO;
import com.hk.basicdata.supplier.domain.vo.SupplierVO;
import com.hk.basicdata.supplier.service.ISupplierService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 供应商管理接口。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
@RestController
@RequestMapping("/supplier")
public class SupplierController extends BaseController {

    @Resource
    private ISupplierService supplierService;

    /**
     * 分页查询供应商。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody SupplierDTO query) {
        startPage();
        List<SupplierVO> rows = supplierService.selectSupplierList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的供应商详情。
     *
     * @param id 供应商标识
     * @return 供应商详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<SupplierVO> getInfo(@PathVariable Long id) {
        SupplierDTO query = new SupplierDTO();
        query.setId(id);
        List<SupplierVO> rows = supplierService.selectSupplierList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增供应商。
     *
     * @param dto 供应商数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "供应商", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody SupplierDTO dto) {
        return toAjax(supplierService.insertSupplier(dto));
    }

    /**
     * 修改供应商。
     *
     * @param dto 供应商数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "供应商", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody SupplierDTO dto) {
        return toAjax(supplierService.updateSupplier(dto));
    }

    /**
     * 删除供应商。
     *
     * @param ids 供应商标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "供应商", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(supplierService.removeBatchByIds(Arrays.asList(ids)));
    }


    /**
     * 分页获取启用供应商选项，每页十条。
     *
     * @param pageNum 页码
     * @return 供应商编码及名称选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<String>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Supplier> rows = supplierService.list(Wrappers.<Supplier>lambdaQuery()
                .eq(Supplier::getStatus, CommonStatus.ENABLED.getCode()));
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getSupplierName() + "（" + row.getSupplierCode() + "）", row.getSupplierCode())));
    }
}
