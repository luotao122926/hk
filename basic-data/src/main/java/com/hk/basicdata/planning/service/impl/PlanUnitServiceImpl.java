package com.hk.basicdata.planning.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.planning.convert.PlanUnitConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.PlanParameter;
import com.hk.basicdata.planning.domain.PlanUnit;
import com.hk.basicdata.planning.domain.dto.PlanUnitDTO;
import com.hk.basicdata.planning.domain.vo.PlanUnitVO;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.planning.mapper.PlanLocationMapper;
import com.hk.basicdata.planning.mapper.PlanParameterMapper;
import com.hk.basicdata.planning.mapper.PlanUnitMapper;
import com.hk.basicdata.planning.service.IPlanUnitService;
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
                .in(PlanParameter::getPlanUnitId, ids)) > 0) {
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
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectPlanUnitList",
                () -> getBaseMapper().selectPlanUnitList(query));
    }

    /**
     * 校验并新增计划单元。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertPlanUnit(PlanUnitDTO dto) {
        PlanUnit entity = planUnitConvert.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        return save(entity);
    }

    /**
     * 校验并更新计划单元。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePlanUnit(PlanUnitDTO dto) {
        PlanUnit original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的计划单元不存在");
        }
        PlanUnit entity = planUnitConvert.toEntity(dto);
        validateAndFill(entity, original);
        return updateById(entity);
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param entity   待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(PlanUnit entity, PlanUnit original) {
        if (count(Wrappers.<PlanUnit>lambdaQuery()
                .eq(PlanUnit::getItemCode, entity.getItemCode())
                .eq(PlanUnit::getPlanLocationCode, entity.getPlanLocationCode())
                .ne(original != null, PlanUnit::getId, entity.getId())) > 0) {
            throw new ServiceException("物料与计划地点组合已存在");
        }
        Item item = itemMapper.selectOne(Wrappers.<Item>lambdaQuery().eq(Item::getItemCode, entity.getItemCode()));
        if (item == null) {
            throw new ServiceException("物料编码不存在");
        }
        PlanLocation location = planLocationMapper.selectOne(Wrappers.<PlanLocation>lambdaQuery()
                .eq(PlanLocation::getPlanLocationCode, entity.getPlanLocationCode()));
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
            entity.setStatus(original != null ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var violations = validator.validate(planUnitConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
    }
}


