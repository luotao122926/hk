package com.hk.basicdata.service.impl;

import com.hk.basicdata.convert.EquipmentConvert;
import com.hk.basicdata.domain.Equipment;
import com.hk.basicdata.domain.dto.EquipmentDTO;
import com.hk.basicdata.domain.vo.EquipmentVO;
import com.hk.basicdata.mapper.EquipmentMapper;
import com.hk.basicdata.service.IEquipmentService;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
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
public class EquipmentServiceImpl extends BaseServiceImpl<EquipmentMapper, Equipment, EquipmentVO> implements IEquipmentService {

    @Resource
    private EquipmentMapper equipmentMapper;

    @Resource
    private EquipmentConvert equipmentConvert;

    /**
     * 根据条件及当前页面数据权限查询设备信息列表。
     *
     * @param query 查询条件
     * @return 设备信息列表
     */
    @Override
    public List<EquipmentVO> selectEquipmentList(EquipmentDTO query) {
        return queryWithDataPermission(EquipmentMapper.class, "selectEquipmentList",
                () -> equipmentMapper.selectEquipmentList(query));
    }

    /**
     * 校验设备代码是否唯一。
     *
     * @param dto 设备信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkEquipmentCodeUnique(EquipmentDTO dto) {
        Equipment equipment = equipmentConvert.toEntity(dto);
        Long currentId = StringUtils.isNull(equipment.getId()) ? -1L : equipment.getId();
        EquipmentVO source = equipmentMapper.selectByEquipmentCode(equipment.getEquipmentCode());
        Equipment existing = source == null ? null : equipmentConvert.toEntityFromVo(source);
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
