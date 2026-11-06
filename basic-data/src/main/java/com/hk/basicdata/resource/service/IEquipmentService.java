package com.hk.basicdata.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.resource.domain.Equipment;
import com.hk.basicdata.resource.domain.dto.EquipmentDTO;
import com.hk.basicdata.resource.domain.vo.EquipmentVO;

import java.util.List;

/**
 * 设备信息服务。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
public interface IEquipmentService extends IService<Equipment> {

    /**
     * 根据条件查询设备信息列表。
     *
     * @param query 查询条件
     * @return 设备信息列表
     */
    List<EquipmentVO> selectEquipmentList(EquipmentDTO query);

    /**
     * 仅根据设备代码校验唯一性，不排除当前记录。
     *
     * @param equipmentCode 设备代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkEquipmentCodeUnique(String equipmentCode);

    /**
     * 批量删除设备信息。
     *
     * @param ids 数据主键数组
     * @return 删除的数据量
     */
    int deleteEquipmentByIds(Long[] ids);
}
