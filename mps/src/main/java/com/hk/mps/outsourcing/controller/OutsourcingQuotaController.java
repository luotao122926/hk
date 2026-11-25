package com.hk.mps.outsourcing.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.mps.outsourcing.domain.dto.OutsourcingQuotaDTO;
import com.hk.mps.outsourcing.domain.vo.OutsourcingQuotaVO;
import com.hk.mps.outsourcing.service.IOutsourcingQuotaService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 外协限额管理接口。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
@RestController
@RequestMapping("/outsourcingQuota")
public class OutsourcingQuotaController extends BaseController {

    @Resource
    private IOutsourcingQuotaService outsourcingQuotaService;

    /**
     * 分页查询外协限额。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody OutsourcingQuotaDTO query) {
        startPage();
        List<OutsourcingQuotaVO> rows = outsourcingQuotaService.selectOutsourcingQuotaList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的外协限额详情。
     *
     * @param id 外协限额标识
     * @return 外协限额详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<OutsourcingQuotaVO> getInfo(@PathVariable Long id) {
        OutsourcingQuotaDTO query = new OutsourcingQuotaDTO();
        query.setId(id);
        List<OutsourcingQuotaVO> rows = outsourcingQuotaService.selectOutsourcingQuotaList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增外协限额。
     *
     * @param dto 外协限额数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "外协限额", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody OutsourcingQuotaDTO dto) {
        return toAjax(outsourcingQuotaService.insertOutsourcingQuota(dto));
    }

    /**
     * 修改外协限额。
     *
     * @param dto 外协限额数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "外协限额", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody OutsourcingQuotaDTO dto) {
        return toAjax(outsourcingQuotaService.updateOutsourcingQuota(dto));
    }

    /**
     * 删除外协限额。
     *
     * @param ids 外协限额标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "外协限额", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(outsourcingQuotaService.removeBatchByIds(Arrays.asList(ids)));
    }
}
