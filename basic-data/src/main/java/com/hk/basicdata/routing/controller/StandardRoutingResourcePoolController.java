package com.hk.basicdata.routing.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.routing.domain.dto.StandardRoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingResourcePoolVO;
import com.hk.basicdata.routing.service.IStandardRoutingResourcePoolService;
import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.routing.mapper.StandardRoutingMapper;
import com.hk.common.core.web.domain.LabelValue;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 标准工序资源池管理接口。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@RestController
@RequestMapping("/standardRoutingResourcePool")
public class StandardRoutingResourcePoolController extends BaseController {

    @Resource
    private IStandardRoutingResourcePoolService standardRoutingResourcePoolService;

    @Resource
    private StandardRoutingMapper standardRoutingMapper;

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
     * 分页提供标准工序名称与编码选项，不将来源页面的关联过滤条件用于关联查询。
     *
     * @param pageNum 选项页码
     * @return 标准工序选项，值保留默认技术主键
     */
    @GetMapping("/standardRoutingOptions")
    public AjaxResult<?> standardRoutingOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<StandardRouting> rows = standardRoutingMapper.selectList(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getStandardRoutingName() + "（" + row.getStandardRoutingCode() + "）", row.getId())));
    }

    /**
     * 分页查询标准工序资源池。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody StandardRoutingResourcePoolDTO query) {
        startPage();
        List<StandardRoutingResourcePoolVO> rows = standardRoutingResourcePoolService.selectStandardRoutingResourcePoolList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的标准工序资源池详情。
     *
     * @param id 标准工序资源池标识
     * @return 标准工序资源池详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<StandardRoutingResourcePoolVO> getInfo(@PathVariable Long id) {
        StandardRoutingResourcePoolDTO query = new StandardRoutingResourcePoolDTO();
        query.setId(id);
        List<StandardRoutingResourcePoolVO> rows = standardRoutingResourcePoolService.selectStandardRoutingResourcePoolList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增标准工序资源池。
     *
     * @param dto 标准工序资源池数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "标准工序资源池", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody StandardRoutingResourcePoolDTO dto) {
        return toAjax(standardRoutingResourcePoolService.insertStandardRoutingResourcePool(dto));
    }

    /**
     * 修改标准工序资源池。
     *
     * @param dto 标准工序资源池数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "标准工序资源池", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody StandardRoutingResourcePoolDTO dto) {
        return toAjax(standardRoutingResourcePoolService.updateStandardRoutingResourcePool(dto));
    }

    /**
     * 删除标准工序资源池。
     *
     * @param ids 标准工序资源池标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "标准工序资源池", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(standardRoutingResourcePoolService.removeBatchByIds(Arrays.asList(ids)));
    }
}
