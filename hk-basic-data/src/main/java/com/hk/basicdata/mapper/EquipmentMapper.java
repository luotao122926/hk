package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.Equipment;

import java.util.List;

/**
 * 设备信息数据访问接口。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
public interface EquipmentMapper extends BaseMapper<Equipment> {

    /**
     * 根据条件查询设备信息列表。
     *
     * @param equipment 查询条件
     * @return 设备信息列表
     */
    List<Equipment> selectEquipmentList(Equipment equipment);

    /**
     * 根据设备代码查询设备信息。
     *
     * @param equipmentCode 设备代码
     * @return 设备信息，不存在时返回空
     */
    Equipment selectByEquipmentCode(String equipmentCode);
}
