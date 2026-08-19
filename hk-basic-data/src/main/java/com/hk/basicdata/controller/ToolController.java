package com.hk.basicdata.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.basicdata.convert.ToolConvert;
import com.hk.basicdata.domain.Tool;
import com.hk.basicdata.domain.dto.ToolDTO;
import com.hk.basicdata.service.IToolService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 工具信息管理接口。
 *
 * @author hk
 * @date 2026-08-19 11:40:00
 */
@RestController
@RequestMapping("/tool")
public class ToolController extends BaseController {

    /**
     * 工具信息服务。
     */
    @Resource
    private IToolService toolService;

    /**
     * 工具信息模型转换器。
     */
    @Resource
    private ToolConvert toolConvert;

    /**
     * 分页查询工具信息。
     *
     * @param query 查询条件
     * @return 分页工具信息
     */
    @GetMapping("/list")
    public TableDataInfo list(ToolDTO query) {
        Tool tool = toolConvert.toEntity(query);
        startPage();
        List<Tool> list = toolService.selectToolList(tool);
        return getDataTable(list, toolConvert.toVoList(list));
    }

    /**
     * 查询工具信息详情。
     *
     * @param id 工具标识
     * @return 工具信息详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(toolConvert.toVo(toolService.getById(id)));
    }

    /**
     * 新增工具信息。
     *
     * @param dto 工具信息
     * @return 操作结果
     */
    @Log(title = "工具管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ToolDTO dto) {
        Tool tool = toolConvert.toEntity(dto);
        if (!toolService.checkToolCodeUnique(tool)) {
            return error("新增工具'" + tool.getToolName() + "'失败，工具代码已存在");
        }
        tool.setCreateBy(SecurityUtils.getUsername());
        return toAjax(toolService.save(tool));
    }

    /**
     * 修改工具信息。
     *
     * @param dto 工具信息
     * @return 操作结果
     */
    @Log(title = "工具管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ToolDTO dto) {
        Tool tool = toolConvert.toEntity(dto);
        if (!toolService.checkToolCodeUnique(tool)) {
            return error("修改工具'" + tool.getToolName() + "'失败，工具代码已存在");
        }
        tool.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(toolService.updateById(tool));
    }

    /**
     * 批量删除工具信息。
     *
     * @param ids 工具标识数组
     * @return 操作结果
     */
    @Log(title = "工具管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(toolService.deleteToolByIds(ids));
    }
}
