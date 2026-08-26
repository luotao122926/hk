package com.hk.basicdata.service.impl;

import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.basicdata.domain.Equipment;
import com.hk.basicdata.domain.dto.EquipmentDTO;
import com.hk.basicdata.mapper.EquipmentMapper;
import com.hk.basicdata.service.IEquipmentService;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 设备信息服务实现。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@Service
public class EquipmentServiceImpl extends BatchServiceImpl<EquipmentMapper, Equipment> implements IEquipmentService {

    /**
     * 设备信息数据访问接口。
     */
    @Resource
    private EquipmentMapper equipmentMapper;

    /**
     * 根据条件查询设备信息列表。
     *
     * @param query 查询条件
     * @return 设备信息列表
     */
    @Override
    public List<Equipment> selectEquipmentList(EquipmentDTO query) {
        return equipmentMapper.selectEquipmentList(query);
    }

    /**
     * 校验设备代码是否唯一。
     *
     * @param equipment 设备信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkEquipmentCodeUnique(Equipment equipment) {
        Long currentId = StringUtils.isNull(equipment.getId()) ? -1L : equipment.getId();
        Equipment existing = equipmentMapper.selectByEquipmentCode(equipment.getEquipmentCode());
        return StringUtils.isNull(existing) || existing.getId().longValue() == currentId.longValue();
    }

    /**
     * 批量删除设备信息。
     *
     * @param ids 数据主键数组
     * @return 删除的数据量
     */
    @Override
    public int deleteEquipmentByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
