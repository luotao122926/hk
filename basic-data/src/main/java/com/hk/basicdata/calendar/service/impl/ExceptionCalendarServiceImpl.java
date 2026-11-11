package com.hk.basicdata.calendar.service.impl;

import com.hk.basicdata.calendar.convert.ExceptionCalendarConvert;
import com.hk.basicdata.calendar.domain.ExceptionCalendar;
import com.hk.basicdata.resource.domain.Resource;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.calendar.enums.CalendarObjectType;
import com.hk.basicdata.calendar.utils.TimeRangeUtils;
import java.util.Objects;
import java.util.stream.Collectors;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.calendar.domain.vo.ExceptionCalendarVO;
import com.hk.basicdata.calendar.mapper.ExceptionCalendarMapper;
import com.hk.basicdata.resource.mapper.ResourceMapper;
import com.hk.basicdata.calendar.service.IExceptionCalendarService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 异常日历业务实现。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Service
public class ExceptionCalendarServiceImpl extends BaseServiceImpl<ExceptionCalendarMapper, ExceptionCalendar, ExceptionCalendarVO> implements IExceptionCalendarService {

    @jakarta.annotation.Resource
    private ExceptionCalendarConvert converter;

    @jakarta.annotation.Resource
    private ResourceMapper relatedMapper;

    @jakarta.annotation.Resource
    private ResourcePoolMapper poolMapper;

    /**
     * 查询当前页面允许访问的主数据。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    @Override
    public List<ExceptionCalendarVO> selectExceptionCalendarList(ExceptionCalendarDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectExceptionCalendarList",
                () -> getBaseMapper().selectExceptionCalendarList(query));
    }

    /**
     * 校验规则编码唯一性与对象关联后新增异常规则。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertExceptionCalendar(ExceptionCalendarDTO dto) {
        ExceptionCalendar entity = converter.toEntity(dto);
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
    public boolean updateExceptionCalendar(ExceptionCalendarDTO dto) {
        ExceptionCalendar original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的异常日历不存在");
        }
        ExceptionCalendar entity = converter.toEntity(dto);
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
    private void validateAndFill(ExceptionCalendar entity) {
        entity.setTimeRanges(TimeRangeUtils.mergeTimeRanges(entity.getTimeRanges()));
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        switch (CalendarObjectType.valueOf(entity.getObjectType())) {
            case RESOURCE -> {
                Resource source = relatedMapper.selectById(entity.getObjectId());
                if (source == null || !Objects.equals(source.getResourceCode(), entity.getObjectCode())) {
                    throw new ServiceException("资源标识与编码不存在或不匹配");
                }
                entity.setObjectName(source.getResourceName());
            }
            case RESOURCE_POOL -> {
                ResourcePool source = poolMapper.selectById(entity.getObjectId());
                if (source == null || !Objects.equals(source.getPoolCode(), entity.getObjectCode())) {
                    throw new ServiceException("资源池标识与编码不存在或不匹配");
                }
                entity.setObjectName(source.getPoolName());
            }
            default -> throw new ServiceException("对象类型不合法");
        }
        var duplicate = getBaseMapper().selectByRuleCode(converter.toDto(entity));
        if (duplicate != null && !Objects.equals(duplicate.getId(), entity.getId())) {
            throw new ServiceException("规则编码已存在");
        }
    }
}
