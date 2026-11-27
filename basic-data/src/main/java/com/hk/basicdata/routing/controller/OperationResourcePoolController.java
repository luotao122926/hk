package com.hk.basicdata.routing.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.routing.domain.dto.OperationResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.OperationResourcePoolVO;
import com.hk.basicdata.routing.service.IOperationResourcePoolService;
import com.hk.basicdata.routing.domain.Operation;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.routing.mapper.OperationMapper;
import com.hk.common.core.web.domain.LabelValue;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 工序资源池管理接口。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@RestController
@RequestMapping("/operationResourcePool")
public class OperationResourcePoolController extends BaseController {

    @Resource
    private IOperationResourcePoolService operationResourcePoolService;

    @Resource
    private OperationMapper operationMapper;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    /**
     * 分页提供资源池名称与编码选项。
     *
     * @param pageNum 选项页码
     * @return 资源池选项，值为资源池编码
     */
    @GetMapping("/poolOptions")
    public AjaxResult<?> poolOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<ResourcePool> rows = resourcePoolMapper.selectList(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getPoolName() + "（" + row.getPoolCode() + "）", row.getPoolCode())));
    }

    /**
     * 分页提供工序名称与编码选项，不将来源页面的关联过滤条件用于关联查询。
     *
     * @param pageNum 选项页码
     * @return 工序选项，值保留默认技术主键
     */
    @GetMapping("/operationOptions")
    public AjaxResult<?> operationOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Operation> rows = operationMapper.selectList(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getOperationName() + "（" + row.getOperationCode() + "）", row.getId())));
    }

    /**
     * 分页查询工序资源池。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody OperationResourcePoolDTO query) {
        startPage();
        List<OperationResourcePoolVO> rows = operationResourcePoolService.selectOperationResourcePoolList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的工序资源池详情。
     *
     * @param id 工序资源池标识
     * @return 工序资源池详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<OperationResourcePoolVO> getInfo(@PathVariable Long id) {
        OperationResourcePoolDTO query = new OperationResourcePoolDTO();
        query.setId(id);
        List<OperationResourcePoolVO> rows = operationResourcePoolService.selectOperationResourcePoolList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增工序资源池。
     *
     * @param dto 工序资源池数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "工序资源池", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody OperationResourcePoolDTO dto) {
        return toAjax(operationResourcePoolService.insertOperationResourcePool(dto));
    }

    /**
     * 修改工序资源池。
     *
     * @param dto 工序资源池数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "工序资源池", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody OperationResourcePoolDTO dto) {
        return toAjax(operationResourcePoolService.updateOperationResourcePool(dto));
    }

    /**
     * 删除工序资源池。
     *
     * @param ids 工序资源池标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "工序资源池", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(operationResourcePoolService.removeBatchByIds(Arrays.asList(ids)));
    }
}
