package com.hk.basicdata.resource.controller;

import com.hk.basicdata.resource.convert.EquipmentConvert;
import com.hk.basicdata.resource.domain.Equipment;
import com.hk.basicdata.resource.domain.dto.EquipmentDTO;
import com.hk.basicdata.resource.domain.vo.EquipmentVO;
import com.hk.basicdata.resource.service.IEquipmentService;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.LabelValuePage;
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
 * 设备管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/equipment")
public class EquipmentController extends BaseController {

    @Resource
    private IEquipmentService equipmentService;
    @Resource
    private EquipmentConvert equipmentConvert;

    /**
     * 分页查询设备信息。
     *
     * @param query 查询条件
     * @return 分页设备信息
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody EquipmentDTO query) {
        startPage();
        List<EquipmentVO> list = equipmentService.selectEquipmentList(query);
        return getDataTable(list, list);
    }

    /**
     * 分页查询设备选项，选项值为设备编码。
     *
     * @param pageNum 页码
     * @return 每页十条的设备名称与编码选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<String>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<EquipmentVO> rows = equipmentService.selectEquipmentList(new EquipmentDTO());
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getEquipmentName() + "（" + row.getEquipmentCode() + "）",
                        row.getEquipmentCode())));
    }

    /**
     * 查询设备信息详情。
     *
     * @param id 数据主键
     * @return 设备信息详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(equipmentConvert.toVo(equipmentService.getById(id)));
    }

    /**
     * 新增设备信息。
     *
     * @param dto 设备信息
     * @return 操作结果
     */
    @Log(title = "设备管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody EquipmentDTO dto) {
        Equipment equipment = equipmentConvert.toEntity(dto);
        if (!equipmentService.checkEquipmentCodeUnique(dto.getEquipmentCode())) {
            return error("新增设备'" + equipment.getEquipmentName() + "'失败，设备代码已存在");
        }
        equipment.setCreateBy(SecurityUtils.getUsername());
        return toAjax(equipmentService.save(equipment));
    }

    /**
     * 修改设备信息。
     *
     * @param dto 设备信息
     * @return 操作结果
     */
    @Log(title = "设备管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody EquipmentDTO dto) {
        Equipment equipment = equipmentConvert.toEntity(dto);
        Equipment original = dto.getId() == null ? null
                : equipmentService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getEquipmentCode(), dto.getEquipmentCode())
                && !equipmentService.checkEquipmentCodeUnique(dto.getEquipmentCode())) {
            return error("修改设备'" + equipment.getEquipmentName() + "'失败，设备代码已存在");
        }
        equipment.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(equipmentService.updateById(equipment));
    }

    /**
     * 批量删除设备信息。
     *
     * @param ids 数据主键数组
     * @return 操作结果
     */
    @Log(title = "设备管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(equipmentService.deleteEquipmentByIds(ids));
    }
}
