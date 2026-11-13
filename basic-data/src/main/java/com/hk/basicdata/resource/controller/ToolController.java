package com.hk.basicdata.resource.controller;

import com.hk.basicdata.resource.convert.ToolConvert;
import com.hk.basicdata.resource.domain.Tool;
import com.hk.basicdata.resource.domain.dto.ToolDTO;
import com.hk.basicdata.resource.domain.vo.ToolVO;
import com.hk.basicdata.resource.service.IToolService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.auth.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 工具管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/tool")
public class ToolController extends BaseController {

    @Resource
    private IToolService toolService;
    @Resource
    private ToolConvert toolConvert;

    /**
     * 分页查询工具信息。
     *
     * @param query 查询条件
     * @return 分页工具信息
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody ToolDTO query) {
        startPage();
        List<ToolVO> list = toolService.selectToolList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询工具信息详情。
     *
     * @param id 工具标识
     * @return 工具信息详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(toolConvert.toVo(toolService.getById(id)));
    }

    /**
     * 新增工具信息。
     *
     * @param dto 工具信息
     * @return 操作结果
     */
    @Log(title = "工具管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody ToolDTO dto) {
        Tool tool = toolConvert.toEntity(dto);
        if (!toolService.checkToolCodeUnique(dto.getToolCode())) {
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
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody ToolDTO dto) {
        Tool tool = toolConvert.toEntity(dto);
        Tool original = dto.getId() == null ? null
                : toolService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getToolCode(), dto.getToolCode())
                && !toolService.checkToolCodeUnique(dto.getToolCode())) {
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
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(toolService.deleteToolByIds(ids));
    }
}
