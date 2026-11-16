package com.hk.basicdata.demand.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.basicdata.demand.convert.DemandConvert;
import com.hk.basicdata.demand.domain.Demand;
import com.hk.basicdata.demand.domain.dto.DemandDTO;
import com.hk.basicdata.demand.domain.vo.DemandVO;
import com.hk.basicdata.demand.mapper.DemandMapper;
import com.hk.basicdata.demand.service.IDemandService;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 其他需求业务实现。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Service
public class DemandServiceImpl extends BaseServiceImpl<DemandMapper, Demand, DemandVO>
        implements IDemandService {

    @Resource
    private DemandConvert demandConvert;

    /**
     * 查询受当前页面数据权限管控的主数据。
     *
     * @param query 查询条件
     * @return 其他需求列表
     */
    @Override
    public List<DemandVO> selectDemandList(DemandDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectDemandList",
                () -> getBaseMapper().selectDemandList(query));
    }

    /**
     * 校验并新增其他需求。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertDemand(DemandDTO dto) {
        Demand entity = demandConvert.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        entity.setUpdateBy(null);
        entity.setUpdateTime(null);
        return save(entity);
    }

    /**
     * 校验并更新其他需求。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateDemand(DemandDTO dto) {
        Demand original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的其他需求不存在");
        }
        Demand entity = demandConvert.toEntity(dto);
        validateAndFill(entity, original);
        entity.setCreateBy(original.getCreateBy());
        entity.setCreateTime(original.getCreateTime());
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        return updateById(entity);
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param entity   待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(Demand entity, Demand original) {
        if (entity.getDemandRowId() == null || entity.getDemandRowId().isBlank()) {
            entity.setDemandRowId(original != null ? original.getDemandRowId() : UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        }
        var violations = validator.validate(demandConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((original == null || !entity.getDemandRowId().equals(original.getDemandRowId()))
                && count(Wrappers.<Demand>lambdaQuery().eq(Demand::getDemandRowId, entity.getDemandRowId())) > 0) {
            throw new ServiceException("需求行编号已存在");
        }
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original != null ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var statusViolations = validator.validateProperty(entity, "status");
        if (!statusViolations.isEmpty()) {
            throw new ServiceException(statusViolations.iterator().next().getMessage());
        }
    }
}
