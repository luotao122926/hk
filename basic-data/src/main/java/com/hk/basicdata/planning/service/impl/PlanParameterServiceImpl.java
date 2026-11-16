package com.hk.basicdata.planning.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.planning.convert.PlanParameterConvert;

import com.hk.basicdata.planning.domain.PlanUnit;

import com.hk.basicdata.planning.mapper.PlanUnitMapper;

import com.hk.basicdata.planning.domain.PlanParameter;
import com.hk.basicdata.planning.domain.dto.PlanParameterDTO;
import com.hk.basicdata.planning.domain.vo.PlanParameterVO;

import com.hk.basicdata.planning.mapper.PlanParameterMapper;
import com.hk.basicdata.planning.service.IPlanParameterService;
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

    /**
     * 对计划参数主查询应用当前页面数据权限。
     *
     * @param query 查询条件
     * @return 计划参数列表
     */
    @Override
    public List<PlanParameterVO> selectPlanParameterList(PlanParameterDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectPlanParameterList",
                () -> getBaseMapper().selectPlanParameterList(query));
    }

    /**
     * 校验并新增计划参数。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertPlanParameter(PlanParameterDTO dto) {
        PlanParameter entity = planParameterConvert.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        return save(entity);
    }

    /**
     * 校验并更新计划参数。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePlanParameter(PlanParameterDTO dto) {
        PlanParameter original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的计划参数不存在");
        }
        PlanParameter entity = planParameterConvert.toEntity(dto);
        validateAndFill(entity, original);
        return updateById(entity);
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param entity 待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(PlanParameter entity, PlanParameter original) {
        PlanUnit unit = planUnitMapper.selectOne(Wrappers.<PlanUnit>lambdaQuery()
                .eq(PlanUnit::getId, entity.getPlanUnitId()));
        if (unit == null) {
            throw new ServiceException("计划单元标识不存在");
        }
        if (count(Wrappers.<PlanParameter>lambdaQuery().eq(PlanParameter::getPlanUnitId, unit.getId())
                .ne(original != null, PlanParameter::getId, entity.getId())) > 0) {
            throw new ServiceException("该计划单元已配置计划参数");
        }
        entity.setPlanUnitId(unit.getId());
        var violations = validator.validate(planParameterConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
    }
}


