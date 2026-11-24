package com.hk.basicdata.calendar.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.calendar.convert.ExceptionCalendarConvert;
import com.hk.basicdata.calendar.domain.ExceptionCalendar;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.calendar.domain.vo.ExceptionCalendarVO;
import com.hk.basicdata.calendar.enums.CalendarObjectType;
import com.hk.basicdata.calendar.mapper.ExceptionCalendarMapper;
import com.hk.basicdata.calendar.service.IExceptionCalendarService;
import com.hk.basicdata.calendar.service.IResourceCalendarInstanceService;
import com.hk.basicdata.calendar.utils.TimeRangeUtils;
import com.hk.basicdata.calendar.utils.CalendarObjectSelectionUtils;
import com.hk.basicdata.resource.domain.Resource;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourceMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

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

    @jakarta.annotation.Resource
    private IResourceCalendarInstanceService resourceCalendarService;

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
    public boolean insertExceptionCalendar(ExceptionCalendarDTO dto) {
        ExceptionCalendar entity = converter.toEntity(dto);
        entity.setId(null);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(CommonStatus.ENABLED.getCode());
        }
        validateAndFill(entity);
        boolean saved = save(entity);
        if (saved) {
            resourceCalendarService.refreshChangesAsync(List.of(converter.toDto(entity)));
        }
        return saved;
    }

    /**
     * 填充关联后更新指定记录。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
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
        boolean updated = getBaseMapper().batchUpdate(List.of(entity)) > 0;
        if (updated) {
            resourceCalendarService.refreshChangesAsync(List.of(converter.toDto(entity)));
        }
        return updated;
    }

    /**
     * 转换批量新增请求并统一走批量持久化入口。
     *
     * @param rows 新增数据
     * @return 是否保存成功
     */
    @Override
    public boolean insertExceptionCalendarBatch(List<ExceptionCalendarDTO> rows) {
        return rows != null && !rows.isEmpty() && saveBatch(rows.stream().map(converter::toEntity).toList());
    }

    /**
     * 转换批量修改请求，按修改后的异常时间段提交增量扣减。
     *
     * @param rows 修改数据
     * @return 是否保存成功
     */
    @Override
    public boolean updateExceptionCalendarBatch(List<ExceptionCalendarDTO> rows) {
        return rows != null && !rows.isEmpty() && updateBatchById(rows.stream().map(converter::toEntity).toList());
    }

    /**
     * 删除异常规则，历史已扣减时间保留，由全量刷新统一恢复。
     *
     * @param ids 异常日历标识集合
     * @return 是否删除成功
     */
    @Override
    public boolean deleteExceptionCalendarByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return removeBatchByIds(ids);
    }

    /**
     * 批量新增后合并提交一个任务，导入同样经过此入口，避免逐行刷新。
     *
     * @param entities 待新增规则
     * @param batchSize 数据库分片大小
     * @return 是否保存成功
     */
    @Override
    public boolean saveBatch(Collection<ExceptionCalendar> entities, int batchSize) {
        if (entities == null || entities.isEmpty()) {
            return false;
        }
        entities.forEach(entity -> entity.setId(null));
        validateBatch(entities, Map.of());
        boolean saved = super.saveBatch(entities, batchSize);
        if (saved) {
            resourceCalendarService.refreshChangesAsync(entities.stream().map(converter::toDto).toList());
        }
        return saved;
    }

    /**
     * 批量校验修改数据，仅提交修改后的规则用于增量扣减。
     *
     * @param entities 待修改规则
     * @param batchSize 数据库分片大小
     * @return 是否更新成功
     */
    @Override
    public boolean updateBatchById(Collection<ExceptionCalendar> entities, int batchSize) {
        if (entities == null || entities.isEmpty()) {
            return false;
        }
        var ids = entities.stream().map(ExceptionCalendar::getId).toList();
        if (ids.contains(null) || new HashSet<>(ids).size() != ids.size()) {
            throw new ServiceException("批量修改的异常日历标识不能为空或重复");
        }
        var originals = BatchQueryUtils.query(ids, batch -> getBaseMapper().selectList(
                Wrappers.<ExceptionCalendar>lambdaQuery().in(ExceptionCalendar::getId, batch))).stream()
                .collect(Collectors.toMap(ExceptionCalendar::getId, row -> row));
        if (originals.size() != ids.size()) {
            throw new ServiceException("部分待修改的异常日历不存在");
        }
        validateBatch(entities, originals);
        boolean updated = super.updateBatchById(entities, batchSize);
        if (updated) {
            resourceCalendarService.refreshChangesAsync(entities.stream().map(converter::toDto).toList());
        }
        return updated;
    }

    /**
     * 批量校验对象、日期及编码，关联和历史编码一次分片读取，避免逐行查询。
     *
     * @param entities 当前批次
     * @param originals 修改前记录，新增时为空
     */
    private void validateBatch(Collection<ExceptionCalendar> entities, Map<Long, ExceptionCalendar> originals) {
        for (ExceptionCalendar entity : entities) {
            if (entity.getStatus() == null || entity.getStatus().isBlank()) {
                var original = entity.getId() == null ? null : originals.get(entity.getId());
                entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
            }
            entity.setTimeRanges(TimeRangeUtils.mergeTimeRanges(entity.getTimeRanges()));
            var violations = validator.validate(converter.toDto(entity));
            if (!violations.isEmpty()) {
                throw new ServiceException(violations.iterator().next().getMessage());
            }
        }
        var poolIds = entities.stream().filter(row -> CalendarObjectType.RESOURCE_POOL.getCode().equals(row.getObjectType()))
                .flatMap(row -> CalendarObjectSelectionUtils.ids(row.getObjectId()).stream())
                .filter(id -> !"*".equals(id)).distinct().toList();
        var resourceIds = entities.stream().filter(row -> CalendarObjectType.RESOURCE.getCode().equals(row.getObjectType()))
                .flatMap(row -> CalendarObjectSelectionUtils.ids(row.getObjectId()).stream())
                .filter(id -> !"*".equals(id)).distinct().toList();
        var pools = BatchQueryUtils.query(poolIds, batch -> poolMapper.selectList(
                Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getId, batch))).stream()
                .collect(Collectors.toMap(row -> row.getId().toString(), row -> row));
        var resources = BatchQueryUtils.query(resourceIds, batch -> relatedMapper.selectList(
                Wrappers.<Resource>lambdaQuery().in(Resource::getId, batch))).stream()
                .collect(Collectors.toMap(row -> row.getId().toString(), row -> row));
        var codes = entities.stream().map(ExceptionCalendar::getRuleCode).distinct().toList();
        Map<String, Long> existing = new LinkedHashMap<>();
        BatchQueryUtils.query(codes, batch -> getBaseMapper().selectList(
                Wrappers.<ExceptionCalendar>lambdaQuery().in(ExceptionCalendar::getRuleCode, batch)))
                .forEach(row -> existing.put(row.getRuleCode().toLowerCase(Locale.ROOT), row.getId()));
        var seen = new HashSet<String>();
        for (ExceptionCalendar entity : entities) {
            String code = entity.getRuleCode().toLowerCase(Locale.ROOT);
            if (!seen.add(code) || existing.containsKey(code) && !Objects.equals(existing.get(code), entity.getId())) {
                throw new ServiceException("规则编码已存在或批次内重复：" + entity.getRuleCode());
            }
            if (fillWildcard(entity)) {
                continue;
            }
            var ids = CalendarObjectSelectionUtils.ids(entity.getObjectId());
            var objectCodes = CalendarObjectSelectionUtils.split(entity.getObjectCode());
            if (ids.size() != objectCodes.size()) {
                throw new ServiceException("对象标识与编码数量不一致");
            }
            var names = new ArrayList<String>();
            for (int index = 0; index < ids.size(); index++) {
                if (CalendarObjectType.RESOURCE_POOL.getCode().equals(entity.getObjectType())) {
                    ResourcePool source = pools.get(ids.get(index));
                    if (source == null || !Objects.equals(source.getPoolCode(), objectCodes.get(index))) {
                        throw new ServiceException("资源池标识与编码不存在或不匹配");
                    }
                    names.add(source.getPoolName());
                } else {
                    Resource source = resources.get(ids.get(index));
                    if (source == null || !Objects.equals(source.getResourceCode(), objectCodes.get(index))) {
                        throw new ServiceException("资源标识与编码不存在或不匹配");
                    }
                    names.add(source.getResourceName());
                }
            }
            entity.setObjectId(String.join(",", ids));
            entity.setObjectCode(String.join(",", objectCodes));
            entity.setObjectName(String.join(",", names));
            var filledViolations = validator.validate(converter.toDto(entity));
            if (!filledViolations.isEmpty()) {
                throw new ServiceException(filledViolations.iterator().next().getMessage());
            }
        }
    }

    /**
     * 校验关联有效性并填充快照，再统一校验请求字段。
     *
     * @param entity 待持久化数据
     * @throws ServiceException 关联不存在或字段不合法时抛出
     */
    private void validateAndFill(ExceptionCalendar entity) {
        validateBatch(List.of(entity), Map.of());
    }
    /**
     * 校验通配标识与编码一致，并填充全部对象的名称快照。
     *
     * @param entity 当前规则
     * @return 是否为全部对象
     */
    private boolean fillWildcard(ExceptionCalendar entity) {
        boolean wildcard = "*".equals(entity.getObjectId());
        if (wildcard != "*".equals(entity.getObjectCode())) {
            throw new ServiceException("全部对象的标识与编码必须同时为*");
        }
        if (wildcard) {
            entity.setObjectName(CalendarObjectType.RESOURCE_POOL.getCode().equals(entity.getObjectType())
                    ? "全部资源池" : "全部资源");
        }
        return wildcard;
    }

}
