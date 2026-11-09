package com.hk.basicdata.resource.service.impl;

import com.hk.basicdata.resource.domain.Equipment;
import com.hk.basicdata.resource.domain.dto.EquipmentDTO;
import com.hk.basicdata.resource.domain.vo.EquipmentVO;
import com.hk.basicdata.resource.mapper.EquipmentMapper;
import com.hk.basicdata.resource.service.IEquipmentService;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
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
public class EquipmentServiceImpl extends BaseServiceImpl<EquipmentMapper, Equipment, EquipmentVO> implements IEquipmentService {

    @Resource
    private EquipmentMapper equipmentMapper;

    /**
     * 根据条件及当前页面数据权限查询设备信息列表。
     *
     * @param query 查询条件
     * @return 设备信息列表
     */
    @Override
    public List<EquipmentVO> selectEquipmentList(EquipmentDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectEquipmentList",
                () -> equipmentMapper.selectEquipmentList(query));
    }

    /**
     * 仅根据设备代码校验唯一性，不排除当前记录。
     *
     * @param equipmentCode 设备代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkEquipmentCodeUnique(String equipmentCode) {
        return equipmentMapper.selectByEquipmentCode(equipmentCode) == null;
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
