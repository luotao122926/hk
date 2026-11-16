package com.hk.basicdata.resource.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.domain.Resource;
import com.hk.basicdata.resource.domain.dto.ResourceDTO;
import com.hk.basicdata.resource.domain.vo.ResourceVO;
import com.hk.basicdata.resource.service.IResourceService;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 资源管理接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@RestController
@RequestMapping("/resource")
public class ResourceController extends BaseController {

    @jakarta.annotation.Resource
    private IResourceService resourceService;

    /**
     * 分页查询资源。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ResourceDTO query) {
        startPage();
        List<ResourceVO> rows = resourceService.selectResourceList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的资源详情。
     *
     * @param id 资源标识
     * @return 资源详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<ResourceVO> getInfo(@PathVariable Long id) {
        ResourceDTO query = new ResourceDTO();
        query.setId(id);
        List<ResourceVO> rows = resourceService.selectResourceList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增资源。
     *
     * @param dto 资源数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "资源", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody ResourceDTO dto) {
        return toAjax(resourceService.insertResource(dto));
    }

    /**
     * 修改资源。
     *
     * @param dto 资源数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "资源", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody ResourceDTO dto) {
        return toAjax(resourceService.updateResource(dto));
    }

    /**
     * 删除资源。
     *
     * @param ids 资源标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "资源", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(resourceService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 分页查询资源选项，选项值为资源编码。
     *
     * @param pageNum 页码
     * @return 每页十条的资源选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<String>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Resource> rows = resourceService.list(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getResourceName() + "（" + row.getResourceCode() + "）",
                        row.getResourceCode())));
    }
}
