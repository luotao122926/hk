package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.Equipment;
import com.hk.basicdata.domain.dto.EquipmentDTO;
import com.hk.basicdata.domain.vo.EquipmentVO;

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
     * 校验设备代码是否唯一。
     *
     * @param dto 设备信息
     * @return 唯一时返回 true
     */
    boolean checkEquipmentCodeUnique(EquipmentDTO dto);

    /**
     * 批量删除设备信息。
     *
     * @param ids 数据主键数组
     * @return 删除的数据量
     */
    int deleteEquipmentByIds(Long[] ids);
}
