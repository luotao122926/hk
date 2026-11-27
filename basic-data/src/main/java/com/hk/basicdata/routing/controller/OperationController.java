package com.hk.basicdata.routing.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.routing.domain.dto.OperationDTO;
import com.hk.basicdata.routing.domain.vo.OperationVO;
import com.hk.basicdata.routing.service.IOperationService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 工序管理接口。
 *
 * @author hk
 * @date 2026-11-27 11:15:00
 */
@RestController
@RequestMapping("/operation")
public class OperationController extends BaseController {

    @Resource
    private IOperationService operationService;

    /**
     * 分页查询工序。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody OperationDTO query) {
        startPage();
        List<OperationVO> rows = operationService.selectOperationList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的工序详情。
     *
     * @param id 工序标识
     * @return 工序详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<OperationVO> getInfo(@PathVariable Long id) {
        OperationDTO query = new OperationDTO();
        query.setId(id);
        List<OperationVO> rows = operationService.selectOperationList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增工序。
     *
     * @param dto 工序数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "工序", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody OperationDTO dto) {
        return toAjax(operationService.insertOperation(dto));
    }

    /**
     * 修改工序。
     *
     * @param dto 工序数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "工序", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody OperationDTO dto) {
        return toAjax(operationService.updateOperation(dto));
    }

    /**
     * 删除工序。
     *
     * @param ids 工序标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "工序", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(operationService.removeBatchByIds(Arrays.asList(ids)));
    }
}
