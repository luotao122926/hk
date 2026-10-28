package com.hk.demand.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.demand.convert.DemandConvert;
import com.hk.demand.domain.Demand;
import com.hk.demand.domain.dto.DemandDTO;
import com.hk.demand.domain.vo.DemandVO;
import com.hk.demand.mapper.DemandMapper;
import com.hk.demand.service.IDemandService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.utils.SecurityUtils;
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

    @Resource
    private Validator validator;

    /**
     * 查询受当前页面数据权限管控的主数据。
     *
     * @param query 查询条件
     * @return 其他需求列表
     */
    @Override
    public List<DemandVO> selectDemandList(DemandDTO query) {
        return queryWithDataPermission(DemandMapper.class, "selectDemandList",
                () -> getBaseMapper().selectDemandList(query));
    }

    /**
     * 校验唯一编号和业务约束后保存，关联名称使用保存时快照。
     *
     * @param dto 请求数据
     * @param update 是否更新
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveDemand(DemandDTO dto, boolean update) {
        Demand original = update && dto.getId() != null ? getById(dto.getId()) : null;
        if (update && original == null) {
            throw new ServiceException("待修改的其他需求不存在");
        }
        if (dto.getDemandRowId() == null || dto.getDemandRowId().isBlank()) {
            dto.setDemandRowId(update ? original.getDemandRowId() : UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        }
        var violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if ((!update || !dto.getDemandRowId().equals(original.getDemandRowId()))
                && count(Wrappers.<Demand>lambdaQuery().eq(Demand::getDemandRowId, dto.getDemandRowId())) > 0) {
            throw new ServiceException("需求行编号已存在");
        }
        Demand entity = demandConvert.toEntity(dto);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(update ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var statusViolations = validator.validateProperty(entity, "status");
        if (!statusViolations.isEmpty()) {
            throw new ServiceException(statusViolations.iterator().next().getMessage());
        }
        if (update) {
            entity.setCreateBy(original.getCreateBy());
            entity.setCreateTime(original.getCreateTime());
            entity.setUpdateBy(SecurityUtils.getUsername());
            entity.setUpdateTime(new Date());
            return updateById(entity);
        }
        entity.setId(null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        entity.setUpdateBy(null);
        entity.setUpdateTime(null);
        return save(entity);
    }
}
