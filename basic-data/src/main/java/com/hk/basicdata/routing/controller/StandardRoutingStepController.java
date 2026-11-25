package com.hk.basicdata.routing.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.routing.domain.dto.StandardRoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingStepVO;
import com.hk.basicdata.routing.service.IStandardRoutingStepService;
import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.routing.mapper.StandardRoutingMapper;
import com.hk.common.core.web.domain.LabelValue;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 标准工艺路径管理接口。
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@RestController
@RequestMapping("/standardRoutingStep")
public class StandardRoutingStepController extends BaseController {

    @Resource
    private IStandardRoutingStepService standardRoutingStepService;

    @Resource
    private StandardRoutingMapper standardRoutingMapper;

    /**
     * 分页提供标准工序名称与编码选项，不将来源页面的步骤过滤条件用于关联查询。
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
     * 分页查询标准工艺路径。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody StandardRoutingStepDTO query) {
        startPage();
        List<StandardRoutingStepVO> rows = standardRoutingStepService.selectStandardRoutingStepList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的标准工艺路径详情。
     *
     * @param id 标准工艺路径标识
     * @return 标准工艺路径详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<StandardRoutingStepVO> getInfo(@PathVariable Long id) {
        StandardRoutingStepDTO query = new StandardRoutingStepDTO();
        query.setId(id);
        List<StandardRoutingStepVO> rows = standardRoutingStepService.selectStandardRoutingStepList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增标准工艺路径。
     *
     * @param dto 标准工艺路径数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "标准工艺路径", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody StandardRoutingStepDTO dto) {
        return toAjax(standardRoutingStepService.insertStandardRoutingStep(dto));
    }

    /**
     * 修改标准工艺路径。
     *
     * @param dto 标准工艺路径数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "标准工艺路径", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody StandardRoutingStepDTO dto) {
        return toAjax(standardRoutingStepService.updateStandardRoutingStep(dto));
    }

    /**
     * 删除标准工艺路径。
     *
     * @param ids 标准工艺路径标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "标准工艺路径", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(standardRoutingStepService.removeBatchByIds(Arrays.asList(ids)));
    }
}
