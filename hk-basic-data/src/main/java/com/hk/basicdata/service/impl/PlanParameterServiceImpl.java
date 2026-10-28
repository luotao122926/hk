package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.PlanParameterConvert;

import com.hk.basicdata.domain.PlanUnit;

import com.hk.basicdata.mapper.PlanUnitMapper;

import com.hk.basicdata.domain.PlanParameter;
import com.hk.basicdata.domain.dto.PlanParameterDTO;
import com.hk.basicdata.domain.vo.PlanParameterVO;

import com.hk.basicdata.mapper.PlanParameterMapper;
import com.hk.basicdata.service.IPlanParameterService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 计划参数业务实现。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Service
public class PlanParameterServiceImpl extends BaseServiceImpl<PlanParameterMapper, PlanParameter, PlanParameterVO>
        implements IPlanParameterService {

    @Resource
    private PlanParameterConvert planParameterConvert;

    @Resource
    private PlanUnitMapper planUnitMapper;

    @Resource
    private Validator validator;

    /**
     * 对计划参数主查询应用当前页面数据权限。
     *
     * @param query 查询条件
     * @return 计划参数列表
     */
    @Override
    public List<PlanParameterVO> selectPlanParameterList(PlanParameterDTO query) {
        return queryWithDataPermission(PlanParameterMapper.class, "selectPlanParameterList",
                () -> getBaseMapper().selectPlanParameterList(query));
    }

    /**
     * 校验计划单元及参数唯一性后保存。
     *
     * @param dto 计划参数数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean savePlanParameter(PlanParameterDTO dto, boolean update) {
        PlanParameter original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的计划参数不存在");
        }
        PlanParameter entity = planParameterConvert.toEntity(dto);
        PlanUnit unit = planUnitMapper.selectOne(Wrappers.<PlanUnit>lambdaQuery()
                .eq(PlanUnit::getPlanUnitId, dto.getPlanUnitId()));
        if (unit == null) {
            throw new ServiceException("计划单元编号不存在");
        }
        if (count(Wrappers.<PlanParameter>lambdaQuery().eq(PlanParameter::getPlanUnitId, unit.getPlanUnitId())
                .ne(update, PlanParameter::getId, update ? original.getId() : null)) > 0) {
            throw new ServiceException("该计划单元已配置计划参数");
        }
        entity.setPlanUnitRecordId(unit.getId());
        entity.setPlanUnitId(unit.getPlanUnitId());
        var violations = validator.validate(planParameterConvert.toDto(entity));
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


