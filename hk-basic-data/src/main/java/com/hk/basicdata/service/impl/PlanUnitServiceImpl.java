package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.PlanUnitConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.domain.PlanParameter;
import com.hk.basicdata.mapper.PlanParameterMapper;
import com.hk.basicdata.mapper.PlanLocationMapper;
import com.hk.basicdata.mapper.PlanUnitMapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import java.util.Objects;
import com.hk.basicdata.domain.dto.PlanUnitDTO;
import com.hk.basicdata.domain.vo.PlanUnitVO;

import com.hk.basicdata.service.IPlanUnitService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 计划单元业务实现。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Service
public class PlanUnitServiceImpl extends BaseServiceImpl<PlanUnitMapper, PlanUnit, PlanUnitVO>
        implements IPlanUnitService {

    @Resource
    private PlanUnitConvert planUnitConvert;

    @Resource
    private PlanParameterMapper planParameterMapper;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private PlanLocationMapper planLocationMapper;

    @Resource
    private Validator validator;

    /**
     * 删除前检查计划参数关联，避免留下无所属单元的参数。
     *
     * @param ids 计划单元标识
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removePlanUnits(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        if (planParameterMapper.selectCount(Wrappers.<PlanParameter>lambdaQuery()
                .in(PlanParameter::getPlanUnitRecordId, ids)) > 0) {
            throw new ServiceException("计划单元已配置计划参数，请先删除计划参数");
        }
        return removeBatchByIds(ids);
    }

    /**
     * 对计划单元主查询应用当前页面数据权限。
     *
     * @param query 查询条件
     * @return 计划单元列表
     */
    @Override
    public List<PlanUnitVO> selectPlanUnitList(PlanUnitDTO query) {
        return queryWithDataPermission(PlanUnitMapper.class, "selectPlanUnitList",
                () -> getBaseMapper().selectPlanUnitList(query));
    }

    /**
     * 校验物料与计划地点唯一性并保存来源快照。
     *
     * @param dto 计划单元数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean savePlanUnit(PlanUnitDTO dto, boolean update) {
        PlanUnit original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的计划单元不存在");
        }
        PlanUnit entity = planUnitConvert.toEntity(dto);
        if (update) {
            if (dto.getPlanUnitId() != null && !dto.getPlanUnitId().isBlank()
                    && !Objects.equals(dto.getPlanUnitId(), original.getPlanUnitId())) {
                throw new ServiceException("计划单元编号不允许修改");
            }
            entity.setPlanUnitId(original.getPlanUnitId());
        } else {
            entity.setPlanUnitId(PlanUnit.NUMBER_PREFIX + IdWorker.getIdStr());
        }
        if (count(Wrappers.<PlanUnit>lambdaQuery()
                .eq(PlanUnit::getItemCode, dto.getItemCode())
                .eq(PlanUnit::getPlanLocationCode, dto.getPlanLocationCode())
                .ne(update, PlanUnit::getId, update ? original.getId() : null)) > 0) {
            throw new ServiceException("物料与计划地点组合已存在");
        }
        Item item = itemMapper.selectOne(Wrappers.<Item>lambdaQuery().eq(Item::getItemCode, dto.getItemCode()));
        if (item == null) {
            throw new ServiceException("物料编码不存在");
        }
        PlanLocation location = planLocationMapper.selectOne(Wrappers.<PlanLocation>lambdaQuery()
                .eq(PlanLocation::getPlanLocationCode, dto.getPlanLocationCode()));
        if (location == null) {
            throw new ServiceException("计划地点代码不存在");
        }
        entity.setItemId(item.getId());
        entity.setItemCode(item.getItemCode());
        entity.setItemName(item.getItemName());
        entity.setPlanLocationId(location.getId());
        entity.setPlanLocationCode(location.getPlanLocationCode());
        entity.setPlanLocationName(location.getLocationName());
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(update ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var violations = validator.validate(planUnitConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if (update) {
            return updateById(entity);
        }
        entity.setId(null);
        return save(entity);
    }
}


