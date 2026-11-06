package com.hk.basicdata.resource.mapper;

import com.hk.basicdata.resource.domain.Equipment;
import com.hk.basicdata.resource.domain.dto.EquipmentDTO;
import com.hk.basicdata.resource.domain.vo.EquipmentVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 设备信息数据访问接口。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
public interface EquipmentMapper extends BatchMapper<Equipment> {

    /**
     * 根据查询条件查询设备信息列表。
     *
     * @param query 查询条件
     * @return 设备信息列表
     */
    List<EquipmentVO> selectEquipmentList(EquipmentDTO query);

    /**
     * 根据设备代码查询设备信息。
     *
     * @param equipmentCode 设备代码
     * @return 设备信息，不存在时返回空
     */
    EquipmentVO selectByEquipmentCode(String equipmentCode);
}
