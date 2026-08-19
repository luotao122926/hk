package com.hk.basicdata.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.basicdata.convert.EquipmentConvert;
import com.hk.basicdata.domain.Equipment;
import com.hk.basicdata.domain.dto.EquipmentDTO;
import com.hk.basicdata.service.IEquipmentService;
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
 * 设备信息管理接口。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@RestController
@RequestMapping("/equipment")
public class EquipmentController extends BaseController {

    /**
     * 设备信息服务。
     */
    @Resource
    private IEquipmentService equipmentService;

    /**
     * 设备信息模型转换器。
     */
    @Resource
    private EquipmentConvert equipmentConvert;

    /**
     * 分页查询设备信息。
     *
     * @param query 查询条件
     * @return 分页设备信息
     */
    @GetMapping("/list")
    public TableDataInfo list(EquipmentDTO query) {
        Equipment equipment = equipmentConvert.toEntity(query);
        startPage();
        List<Equipment> list = equipmentService.selectEquipmentList(equipment);
        return getDataTable(list, equipmentConvert.toVoList(list));
    }

    /**
     * 查询设备信息详情。
     *
     * @param id 数据主键
     * @return 设备信息详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(equipmentConvert.toVo(equipmentService.getById(id)));
    }

    /**
     * 新增设备信息。
     *
     * @param dto 设备信息
     * @return 操作结果
     */
    @Log(title = "设备管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody EquipmentDTO dto) {
        Equipment equipment = equipmentConvert.toEntity(dto);
        if (!equipmentService.checkEquipmentCodeUnique(equipment)) {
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
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody EquipmentDTO dto) {
        Equipment equipment = equipmentConvert.toEntity(dto);
        if (!equipmentService.checkEquipmentCodeUnique(equipment)) {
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
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(equipmentService.deleteEquipmentByIds(ids));
    }
}
