package com.hk.basicdata.calendar.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.calendar.convert.HolidayRuleConvert;
import com.hk.basicdata.calendar.domain.HolidayRule;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.calendar.domain.vo.HolidayRuleVO;
import com.hk.basicdata.calendar.mapper.HolidayRuleMapper;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.calendar.service.IHolidayRuleService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import com.hk.basicdata.calendar.utils.TimeRangeUtils;

/**
 * 假日规则业务实现。
 *
 * @author hk
 * @date 2026-11-11 15:27:37
 */
@Service
public class HolidayRuleServiceImpl extends BaseServiceImpl<HolidayRuleMapper, HolidayRule, HolidayRuleVO> implements IHolidayRuleService {

    @Resource
    private HolidayRuleConvert converter;

    @Resource
    private OrganizationMapper relatedMapper;

    @Resource
    private Validator validator;

    /**
     * 查询当前页面允许访问的主数据。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    @Override
    public List<HolidayRuleVO> selectHolidayRuleList(HolidayRuleDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectHolidayRuleList",
                () -> getBaseMapper().selectHolidayRuleList(query));
    }

    /**
     * 校验规则编码唯一性、组织关联及放假时间段后新增。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertHolidayRule(HolidayRuleDTO dto) {
        HolidayRule entity = converter.toEntity(dto);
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
    public boolean updateHolidayRule(HolidayRuleDTO dto) {
        HolidayRule original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的假日规则不存在");
        }
        HolidayRule entity = converter.toEntity(dto);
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
    private void validateAndFill(HolidayRule entity) {
        entity.setTimeRanges(TimeRangeUtils.mergeTimeRanges(entity.getTimeRanges()));
        Organization related = relatedMapper.selectOne(Wrappers.<Organization>lambdaQuery()
                .eq(Organization::getOrgCode, entity.getOrgCode()));
        if (related == null) {
            throw new ServiceException("组织编码不存在");
        }
        entity.setOrgId(related.getId());
        entity.setOrgCode(related.getOrgCode());
        entity.setOrgName(related.getOrgName());
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        HolidayRuleVO duplicate = getBaseMapper().selectByRuleCode(converter.toDto(entity));
        if (duplicate != null && !Objects.equals(duplicate.getId(), entity.getId())) {
            throw new ServiceException("规则编码已存在");
        }
    }
}
