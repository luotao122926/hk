package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ExceptionCalendarConvert;
import com.hk.basicdata.domain.ExceptionCalendar;
import com.hk.basicdata.domain.Resource;
import com.hk.basicdata.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.domain.vo.ExceptionCalendarVO;
import com.hk.basicdata.mapper.ExceptionCalendarMapper;
import com.hk.basicdata.mapper.ResourceMapper;
import com.hk.basicdata.service.IExceptionCalendarService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private ExceptionCalendarConvert converter;

    @Autowired
    private ResourceMapper relatedMapper;

    @Autowired
    private Validator validator;

    /**
     * 查询当前页面允许访问的主数据。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    @Override
    public List<ExceptionCalendarVO> selectExceptionCalendarList(ExceptionCalendarDTO query) {
        return queryWithDataPermission(ExceptionCalendarMapper.class, "selectExceptionCalendarList",
                () -> getBaseMapper().selectExceptionCalendarList(query));
    }

    /**
     * 填充关联后新增，记录只由默认主键区分。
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
        Resource related = relatedMapper.selectOne(Wrappers.<Resource>lambdaQuery()
                .eq(Resource::getResourceCode, entity.getResourceCode()));
        if (related == null) {
            throw new ServiceException("资源编码不存在");
        }
        entity.setResourceId(related.getId());
        entity.setResourceCode(related.getResourceCode());
        entity.setResourceName(related.getResourceName());
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
    }
}
