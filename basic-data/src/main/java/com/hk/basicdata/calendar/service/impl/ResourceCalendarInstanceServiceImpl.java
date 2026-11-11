package com.hk.basicdata.calendar.service.impl;

import com.hk.basicdata.calendar.convert.ResourceCalendarInstanceConvert;
import com.hk.basicdata.calendar.domain.ResourceCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.vo.ResourceCalendarInstanceVO;
import com.hk.basicdata.calendar.mapper.ResourceCalendarInstanceMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.mapper.ResourceMapper;
import com.hk.basicdata.calendar.enums.CalendarObjectType;
import com.hk.basicdata.calendar.utils.TimeRangeUtils;
import java.util.Objects;
import com.hk.basicdata.calendar.service.IResourceCalendarInstanceService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 资源日历实例业务实现。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Service
public class ResourceCalendarInstanceServiceImpl extends BaseServiceImpl<ResourceCalendarInstanceMapper, ResourceCalendarInstance, ResourceCalendarInstanceVO> implements IResourceCalendarInstanceService {

    @Resource
    private ResourceCalendarInstanceConvert converter;

    @Resource
    private ResourcePoolMapper poolMapper;

    @Resource
    private ResourceMapper resourceMapper;

    /**
     * 查询当前页面允许访问的主数据。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    @Override
    public List<ResourceCalendarInstanceVO> selectResourceCalendarInstanceList(ResourceCalendarInstanceDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectResourceCalendarInstanceList",
                () -> getBaseMapper().selectResourceCalendarInstanceList(query));
    }

    /**
     * 按业务唯一键保存资源日历，已存在则更新，否则新增。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertResourceCalendarInstance(ResourceCalendarInstanceDTO dto) {
        return saveByCalendarKey(dto);
    }

    /**
     * 按业务唯一键保存资源日历，未匹配时新增，不使用传入主键定位。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateResourceCalendarInstance(ResourceCalendarInstanceDTO dto) {
        return saveByCalendarKey(dto);
    }

    /**
     * 根据业务唯一键确定实际写入记录，并统一执行字段与关联校验。
     *
     * @param dto 业务数据，主键由唯一键匹配结果确定
     * @return 是否保存成功
     */
    private boolean saveByCalendarKey(ResourceCalendarInstanceDTO dto) {
        ResourceCalendarInstance entity = converter.toEntity(dto);
        var existing = getBaseMapper().selectByCalendarKey(dto);
        entity.setId(existing == null ? null : existing.getId());
        ResourceCalendarInstance original = existing == null ? null : getById(existing.getId());
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        String merged = TimeRangeUtils.mergeTimeRanges(entity.getGeneratedAt());
        entity.setGeneratedAt(merged);
        entity.setEffectiveAvailableHours(TimeRangeUtils.calculateAvailableTime(merged));
        validateInstance(entity);
        return existing == null ? save(entity) : getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 校验对象关联、唯一性与日历实例字段。
     *
     * @param entity 待持久化数据
     * @throws ServiceException 关联不存在或字段不合法时抛出
     */
    private void validateInstance(ResourceCalendarInstance entity) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(CommonStatus.ENABLED.getCode());
        }
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if (CalendarObjectType.RESOURCE_POOL.getCode().equals(entity.getObjectType())) {
            var source = poolMapper.selectById(entity.getObjectId());
            if (source == null || !Objects.equals(source.getPoolCode(), entity.getObjectCode())) {
                throw new ServiceException("资源池标识与编码不存在或不匹配");
            }
        } else {
            var source = resourceMapper.selectById(entity.getObjectId());
            if (source == null || !Objects.equals(source.getResourceCode(), entity.getObjectCode())) {
                throw new ServiceException("资源标识与编码不存在或不匹配");
            }
        }
    }
}
