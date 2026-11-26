package com.hk.mps.process.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.mps.process.domain.dto.ProcessSegmentDTO;
import com.hk.mps.process.domain.vo.ProcessSegmentVO;
import com.hk.mps.process.service.IProcessSegmentService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
import com.hk.mps.process.domain.ProcessSegment;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;

/**
 * 工艺段管理接口。
 *
 * @author hk
 * @date 2026-11-25 17:18:00
 */
@RestController
@RequestMapping("/processSegment")
public class ProcessSegmentController extends BaseController {

    @Resource
    private IProcessSegmentService processSegmentService;

    /**
     * 分页查询工艺段。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ProcessSegmentDTO query) {
        startPage();
        List<ProcessSegmentVO> rows = processSegmentService.selectProcessSegmentList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的工艺段详情。
     *
     * @param id 工艺段标识
     * @return 工艺段详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<ProcessSegmentVO> getInfo(@PathVariable Long id) {
        ProcessSegmentDTO query = new ProcessSegmentDTO();
        query.setId(id);
        List<ProcessSegmentVO> rows = processSegmentService.selectProcessSegmentList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增工艺段。
     *
     * @param dto 工艺段数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "工艺段", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody ProcessSegmentDTO dto) {
        return toAjax(processSegmentService.insertProcessSegment(dto));
    }

    /**
     * 修改工艺段。
     *
     * @param dto 工艺段数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "工艺段", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody ProcessSegmentDTO dto) {
        return toAjax(processSegmentService.updateProcessSegment(dto));
    }

    /**
     * 删除工艺段。
     *
     * @param ids 工艺段标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "工艺段", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(processSegmentService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 按页提供工艺段名称和编码选项。
     *
     * @param pageNum 选项页码
     * @return 以工艺段业务编码为值的选项
     */
    @GetMapping("/codeOptions")
    public AjaxResult<LabelValuePage<String>> codeOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<ProcessSegment> rows = processSegmentService.list(Wrappers.emptyWrapper());
        return success(getLabelValuePage(rows, currentPage, row ->
                new LabelValue<>(row.getProcessSegmentName() + "（" + row.getProcessSegmentCode() + "）", row.getProcessSegmentCode())));
    }
}
