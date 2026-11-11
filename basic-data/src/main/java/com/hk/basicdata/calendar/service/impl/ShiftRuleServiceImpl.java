package com.hk.basicdata.calendar.service.impl;

import com.hk.basicdata.calendar.convert.ShiftRuleConvert;
import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftRuleVO;
import com.hk.basicdata.calendar.mapper.ShiftRuleMapper;
import com.hk.basicdata.calendar.service.IShiftRuleService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 班次规则业务实现。
 *
 * @author hk
 * @date 2026-11-11 10:11:36
 */
@Service
public class ShiftRuleServiceImpl extends BaseServiceImpl<ShiftRuleMapper, ShiftRule, ShiftRuleVO> implements IShiftRuleService {

    @Resource
    private ShiftRuleConvert converter;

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
     * 校验字段后新增，记录由默认主键区分。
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
        validateRule(entity);
        return save(entity);
    }

    /**
     * 校验字段后更新指定记录。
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
        validateRule(entity);
        return getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 统一校验班次规则请求字段。
     *
     * @param entity 待持久化数据
     * @throws ServiceException 字段不合法时抛出
     */
    private void validateRule(ShiftRule entity) {
        if (entity.getShiftCode() != null) {
            entity.setShiftCode(entity.getShiftCode().strip());
        }
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        ShiftRuleVO existing = getBaseMapper().selectByShiftCode(converter.toDto(entity));
        if (existing != null && !existing.getId().equals(entity.getId())) {
            throw new ServiceException("班次编码已存在");
        }
    }
}
