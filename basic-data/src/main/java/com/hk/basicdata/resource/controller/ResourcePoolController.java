package com.hk.basicdata.resource.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.dto.ResourcePoolDTO;
import com.hk.basicdata.resource.domain.vo.ResourcePoolVO;
import com.hk.basicdata.resource.service.IResourcePoolService;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 资源池管理接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@RestController
@RequestMapping("/resourcePool")
public class ResourcePoolController extends BaseController {

    @Resource
    private IResourcePoolService resourcePoolService;


    /**
     * 分页查询资源池。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ResourcePoolDTO query) {
        startPage();
        List<ResourcePoolVO> rows = resourcePoolService.selectResourcePoolList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的资源池详情。
     *
     * @param id 资源池标识
     * @return 资源池详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<ResourcePoolVO> getInfo(@PathVariable Long id) {
        ResourcePoolDTO query = new ResourcePoolDTO();
        query.setId(id);
        List<ResourcePoolVO> rows = resourcePoolService.selectResourcePoolList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增资源池。
     *
     * @param dto 资源池数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "资源池", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody ResourcePoolDTO dto) {
        return toAjax(resourcePoolService.insertResourcePool(dto));
    }

    /**
     * 修改资源池。
     *
     * @param dto 资源池数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "资源池", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody ResourcePoolDTO dto) {
        return toAjax(resourcePoolService.updateResourcePool(dto));
    }

    /**
     * 删除资源池。
     *
     * @param ids 资源池标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "资源池", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(resourcePoolService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 分页查询资源池选项，选项值为资源池编码。
     *
     * @param pageNum 页码
     * @return 每页十条的资源池选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<String>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<ResourcePool> rows = resourcePoolService.list(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getPoolName() + "（" + row.getPoolCode() + "）",
                        row.getPoolCode())));
    }
}
