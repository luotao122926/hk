package com.hk.basicdata.calendar.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.calendar.convert.ShiftRuleConvert;
import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftRuleVO;
import com.hk.basicdata.calendar.mapper.ShiftRuleMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.calendar.service.IShiftRuleService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 班次规则业务实现。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Service
public class ShiftRuleServiceImpl extends BaseServiceImpl<ShiftRuleMapper, ShiftRule, ShiftRuleVO> implements IShiftRuleService {

    @Resource
    private ShiftRuleConvert converter;

    @Resource
    private ResourcePoolMapper relatedMapper;

    /**
     * 查询当前页面允许访问的主数据。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    @Override
    public List<ShiftRuleVO> selectShiftRuleList(ShiftRuleDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectShiftRuleList",
                () -> getBaseMapper().selectShiftRuleList(query));
    }

    /**
     * 填充关联后新增，记录只由默认主键区分。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertShiftRule(ShiftRuleDTO dto) {
        ShiftRule entity = converter.toEntity(dto);
        entity.setId(null);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(CommonStatus.ENABLED.getCode());
        }
        validateAndFill(entity);
        return save(entity);
    }

    /**
     * 填充关联后更新指定记录。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateShiftRule(ShiftRuleDTO dto) {
        ShiftRule original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的班次规则不存在");
        }
        ShiftRule entity = converter.toEntity(dto);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original.getStatus());
        }
        validateAndFill(entity);
        return getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 校验关联有效性并填充快照，再统一校验请求字段。
     *
     * @param entity 待持久化数据
     * @throws ServiceException 关联不存在或字段不合法时抛出
     */
    private void validateAndFill(ShiftRule entity) {
        ResourcePool related = relatedMapper.selectOne(Wrappers.<ResourcePool>lambdaQuery()
                .eq(ResourcePool::getPoolCode, entity.getPoolCode()));
        if (related == null) {
            throw new ServiceException("资源池编码不存在");
        }
        entity.setPoolId(related.getId());
        entity.setPoolCode(related.getPoolCode());
        entity.setPoolName(related.getPoolName());
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
    }
}
