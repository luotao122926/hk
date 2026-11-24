package com.hk.basicdata.calendar.service.impl;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.calendar.convert.ExceptionCalendarConvert;
import com.hk.basicdata.calendar.convert.ResourceCalendarInstanceConvert;
import com.hk.basicdata.calendar.domain.ExceptionCalendar;
import com.hk.basicdata.calendar.domain.ResourceCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.CalendarGenerationDTO;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarRefreshTask;
import com.hk.basicdata.calendar.domain.vo.ResourceCalendarInstanceVO;
import com.hk.basicdata.calendar.enums.CalendarObjectType;
import com.hk.basicdata.calendar.mapper.ExceptionCalendarMapper;
import com.hk.basicdata.calendar.mapper.ResourceCalendarInstanceMapper;
import com.hk.basicdata.calendar.service.IResourceCalendarInstanceService;
import com.hk.basicdata.calendar.service.ResourceCalendarRefreshQueue;
import com.hk.basicdata.calendar.utils.CalendarObjectSelectionUtils;
import com.hk.basicdata.calendar.utils.TimeRangeUtils;
import com.hk.basicdata.period.service.IPlanPeriodService;
import com.hk.basicdata.resource.domain.Resource;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourceMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.CollectionUtils;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.security.auth.utils.SecurityUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 资源日历实例业务实现。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Service
public class ResourceCalendarInstanceServiceImpl extends BaseServiceImpl<ResourceCalendarInstanceMapper, ResourceCalendarInstance, ResourceCalendarInstanceVO> implements IResourceCalendarInstanceService {

    @jakarta.annotation.Resource
    private ResourceCalendarInstanceConvert converter;

    @jakarta.annotation.Resource
    private ResourcePoolMapper poolMapper;

    @jakarta.annotation.Resource
    private ResourceMapper resourceMapper;

    @jakarta.annotation.Resource
    private ResourceCalendarRefreshQueue refreshQueue;

    @jakarta.annotation.Resource
    private ObjectProvider<IPlanPeriodService> planPeriods;

    @jakarta.annotation.Resource
    private ExceptionCalendarMapper exceptionMapper;

    @jakarta.annotation.Resource
    private ExceptionCalendarConvert exceptionConvert;

    /**
     * 将全量覆盖任务写入统一队列，执行时读取最新计划周期，避免旧周期回写。
     */
    @Override
    public void refreshAllAsync() {
        refreshQueue.enqueue(new ResourceCalendarRefreshTask(true, List.of(), SecurityUtils.getUsername(), DynamicDataSourceContextHolder.peek()));
    }

    /**
     * 页面全量刷新空闲时在当前线程执行，繁忙时加入统一队列。
     *
     * @return 是否已经直接刷新完成
     * @throws ServiceException 入队或生成失败时抛出
     */
    @Override
    public boolean refreshAll() {
        return refreshQueue.refresh(new ResourceCalendarRefreshTask(true, List.of(), SecurityUtils.getUsername(), DynamicDataSourceContextHolder.peek()));
    }

    /**
     * 固定本批受影响规则快照，提交一个变更任务，不区分新增或修改来源。
     *
     * @param affectedRules 新增或修改后的异常规则
     */
    @Override
    public void refreshChangesAsync(List<ExceptionCalendarDTO> affectedRules) {
        if (affectedRules != null && !affectedRules.isEmpty()) {
            refreshQueue.enqueue(new ResourceCalendarRefreshTask(false, List.copyOf(affectedRules), SecurityUtils.getUsername(), DynamicDataSourceContextHolder.peek()));
        }
    }

    /**
     * 先生成资源池日历，再查询池内资源并生成资源日历，两阶段按对象类型隔离。
     * 全量任务查询有效异常并从全天扣减；增量任务仅使用传入规则，在历史可用时间上继续扣减。
     * 仅处理有效开始日期落在周期内的已启用异常；无历史记录时以全天为基础，不自动恢复旧异常占用。
     *
     * @param task 当前队列任务
     * @throws ServiceException 周期未配置或规则非法时抛出
     */
    @Override
    public void generateCalendars(ResourceCalendarRefreshTask task) {
        var period = planPeriods.getObject().getCurrentPeriod();
        if (period == null) {
            throw new ServiceException("请先配置计划周期后再生成资源池日历");
        }
        if (period.getStartDate() == null || period.getEndDate() == null || period.getEndDate().isBefore(period.getStartDate())) {
            throw new ServiceException("计划周期日期范围不合法");
        }
        LocalDate start = period.getStartDate();
        LocalDate end = period.getEndDate();
        List<LocalDate> dates = start.datesUntil(end.plusDays(1)).toList();
        // 根据参数获取对应的异常规则
        List<ExceptionCalendarDTO> currentRules = task.fullRefresh() ? exceptionMapper.selectList(Wrappers.<ExceptionCalendar>lambdaQuery().eq(ExceptionCalendar::getStatus, CommonStatus.ENABLED.getCode()).between(ExceptionCalendar::getEffectiveFrom, start, end)).stream().map(exceptionConvert::toDto).toList() : (task.affectedRules() == null ? List.<ExceptionCalendarDTO>of() : task.affectedRules()).stream().filter(rule -> CommonStatus.ENABLED.getCode().equals(rule.getStatus())).filter(rule -> rule.getEffectiveFrom() != null && !rule.getEffectiveFrom().isBefore(start) && !rule.getEffectiveFrom().isAfter(end)).toList();
        if (currentRules.isEmpty()) {
            return;
        }
        Map<Long, List<ExceptionCalendarDTO>> poolRules = new LinkedHashMap<>();
        Map<Long, List<ExceptionCalendarDTO>> resourceRules = new LinkedHashMap<>();
        List<ExceptionCalendarDTO> commonPoolRules = new ArrayList<>();
        List<ExceptionCalendarDTO> commonResourceRules = new ArrayList<>();
        // 遍历所有的异常规则，获取到对应的资源池、资源数据，然后生成资源池、资源映射数据
        for (ExceptionCalendarDTO rule : currentRules) {
            var violations = validator.validate(rule);
            if (!violations.isEmpty()) {
                throw new ServiceException("异常规则" + rule.getRuleCode() + "无效：" + violations.iterator().next().getMessage());
            }
            boolean pool = CalendarObjectType.RESOURCE_POOL.getCode().equals(rule.getObjectType());
            if ("*".equals(rule.getObjectId())) {
                (pool ? commonPoolRules : commonResourceRules).add(rule);
            } else {
                var selected = pool ? poolRules : resourceRules;
                for (String id : CalendarObjectSelectionUtils.split(rule.getObjectId())) {
                    selected.computeIfAbsent(Long.valueOf(id), ignored -> new ArrayList<>()).add(rule);
                }
            }
        }
        boolean allPools = task.fullRefresh() || !commonPoolRules.isEmpty();
        boolean allResources = task.fullRefresh() || !commonResourceRules.isEmpty();
        Set<Long> involvedPoolIds = poolRules.keySet();
        // 获取涉及到的资源池信息
        List<ResourcePool> pools;
        if (allPools) {
            pools = poolMapper.selectList(Wrappers.<ResourcePool>lambdaQuery().eq(ResourcePool::getStatus, CommonStatus.ENABLED.getCode()));
        } else {
            pools = BatchQueryUtils.query(involvedPoolIds, batch -> poolMapper.selectList(Wrappers.<ResourcePool>lambdaQuery().eq(ResourcePool::getStatus, CommonStatus.ENABLED.getCode()).in(ResourcePool::getId, batch)));
        }
        // 如果资源池为空，则直接返回
        Map<Long, CalendarGenerationDTO> poolObjects = new LinkedHashMap<>();
        Map<Long, Map<LocalDate, List<String>>> poolExceptions = new LinkedHashMap<>();
        Map<Long, Map<LocalDate, ResourceCalendarInstance>> poolCalendars = new LinkedHashMap<>();
        if (CollectionUtils.isNotEmpty(pools)) {
            for (ResourcePool pool : pools) {
                CalendarGenerationDTO object = new CalendarGenerationDTO();
                object.setObjectId(pool.getId());
                object.setObjectCode(pool.getPoolCode());
                object.setObjectName(pool.getPoolName());
                object.setObjectType(CalendarObjectType.RESOURCE_POOL);
                object.setExceptionRules(poolRules.getOrDefault(pool.getId(), List.of()));
                poolObjects.put(pool.getId(), object);
            }
            // 处理资源池相关的日历资源
            poolExceptions = expandExceptions(poolObjects, commonPoolRules, dates);
            poolCalendars = generatePoolCalendars(task.fullRefresh(), poolObjects, dates, poolExceptions);
        }
        // 获取所有的资源信息，包含池内资源
        List<Resource> selectedResources = allResources ? resourceMapper.selectList(Wrappers.<Resource>lambdaQuery()
                .eq(Resource::getStatus, CommonStatus.ENABLED.getCode())) :
                BatchQueryUtils.query(resourceRules.keySet(), batch -> resourceMapper.selectList(Wrappers.<Resource>lambdaQuery()
                        .eq(Resource::getStatus, CommonStatus.ENABLED.getCode()).in(Resource::getId, batch)));
        Map<Long, Resource> resources = selectedResources.stream().collect(Collectors.toMap(Resource::getId, resource -> resource, (left, right) -> right, LinkedHashMap::new));
        // 补充池内资源信息
        BatchQueryUtils.query(poolObjects.keySet(), batch -> resourceMapper.selectList(Wrappers.<Resource>lambdaQuery()
                .eq(Resource::getStatus, CommonStatus.ENABLED.getCode()).in(Resource::getPoolId, batch)))
                .forEach(resource -> resources.put(resource.getId(), resource));
        generateResourceCalendars(task.fullRefresh(), new ArrayList<>(resources.values()), dates, resourceRules, commonResourceRules, poolExceptions, poolCalendars);
    }

    /**
     * 先生成资源池日历，返回包含历史行的池日历，供资源阶段使用。
     *
     * @param fullRefresh 是否全量覆盖
     * @param objects     资源池身份快照
     * @param dates       周期日期
     * @param exceptions  资源池异常时间段
     * @return 资源池每日可用日历
     */
    private Map<Long, Map<LocalDate, ResourceCalendarInstance>> generatePoolCalendars(boolean fullRefresh, Map<Long, CalendarGenerationDTO> objects, List<LocalDate> dates, Map<Long, Map<LocalDate, List<String>>> exceptions) {
        return writeCalendars(CalendarObjectType.RESOURCE_POOL, fullRefresh, objects, dates, exceptions, Map.of(), Map.of());
    }

    /**
     * 资源池阶段完成后生成池内资源日历，资源自身异常不会反向扣减资源池。
     *
     * @param fullRefresh    是否全量覆盖
     * @param resources      直接选择的资源及涉及资源池内资源的并集
     * @param dates          周期日期
     * @param rules          资源自身异常
     * @param commonRules    全部资源公共异常
     * @param poolExceptions 本次资源池异常
     * @param poolCalendars  资源池阶段的日历结果
     */
    private void generateResourceCalendars(boolean fullRefresh, List<Resource> resources, List<LocalDate> dates, Map<Long, List<ExceptionCalendarDTO>> rules, List<ExceptionCalendarDTO> commonRules, Map<Long, Map<LocalDate, List<String>>> poolExceptions, Map<Long, Map<LocalDate, ResourceCalendarInstance>> poolCalendars) {
        Map<Long, CalendarGenerationDTO> objects = new LinkedHashMap<>();
        Map<Long, Long> parents = new LinkedHashMap<>();
        for (Resource resource : resources) {
            CalendarGenerationDTO object = new CalendarGenerationDTO();
            object.setObjectId(resource.getId());
            object.setObjectCode(resource.getResourceCode());
            object.setObjectName(resource.getResourceName());
            object.setObjectType(CalendarObjectType.RESOURCE);
            object.setPoolId(resource.getPoolId());
            object.setExceptionRules(rules.getOrDefault(resource.getId(), List.of()));
            objects.put(resource.getId(), object);
            if (resource.getPoolId() != null) {
                parents.put(resource.getId(), resource.getPoolId());
            }
        }
        Map<Long, Map<LocalDate, List<String>>> exceptions = expandExceptions(objects, commonRules, dates);
        for (Resource resource : resources) {
            var daily = exceptions.computeIfAbsent(resource.getId(), ignored -> new LinkedHashMap<>());
            (resource.getPoolId() == null ? Map.<LocalDate, List<String>>of() : poolExceptions.getOrDefault(resource.getPoolId(), Map.of())).forEach((date, ranges) -> daily.get(date).addAll(ranges));
        }
        mergeExceptionMatrix(exceptions);
        writeCalendars(CalendarObjectType.RESOURCE, fullRefresh, objects, dates, exceptions, parents, poolCalendars);
    }

    /**
     * 先按相同日期规则汇总各对象异常，再统一匹配周期日期，避免为每个对象重复匹配日期。
     *
     * @param objects     对象信息与专属异常
     * @param commonRules 所选类型的全选公共异常
     * @param dates       周期日期
     * @return 三维异常集合，第一维为对象，第二维为周期日期，第三维为合并排序后的时间段
     */
    private Map<Long, Map<LocalDate, List<String>>> expandExceptions(Map<Long, CalendarGenerationDTO> objects, List<ExceptionCalendarDTO> commonRules, List<LocalDate> dates) {
        Map<Long, Map<LocalDate, List<String>>> result = new LinkedHashMap<>();
        Map<List<Object>, List<LocalDate>> matchingDates = new LinkedHashMap<>();
        Map<ExceptionCalendarDTO, List<String>> parsedRanges = new IdentityHashMap<>();
        for (var object : objects.values()) {
            Map<LocalDate, List<String>> daily = new LinkedHashMap<>();
            dates.forEach(date -> daily.put(date, new ArrayList<>()));
            result.put(object.getObjectId(), daily);
            List<ExceptionCalendarDTO> rules = new ArrayList<>(commonRules);
            rules.addAll(object.getExceptionRules());
            for (ExceptionCalendarDTO rule : rules) {
                List<Object> schedule = Arrays.asList(rule.getRecurrenceType(), rule.getSpecificDate(), rule.getWeekDay(), rule.getMonthDay(), rule.getEffectiveFrom(), rule.getEffectiveTo());
                var matched = matchingDates.computeIfAbsent(schedule, ignored -> dates.stream().filter(date -> matchesDate(rule, date)).toList());
                var ranges = parsedRanges.computeIfAbsent(rule, ignored -> List.of(TimeRangeUtils.mergeTimeRanges(rule.getTimeRanges()).split(",")));
                matched.forEach(date -> daily.get(date).addAll(ranges));
            }
        }
        mergeExceptionMatrix(result);
        return result;
    }

    /**
     * 合并三维集合中同一天重叠、相邻的异常时间段，并按时间顺序排列。
     *
     * @param matrix 对象、日期、时间段三维集合
     */
    private void mergeExceptionMatrix(Map<Long, Map<LocalDate, List<String>>> matrix) {
        matrix.values().forEach(daily -> daily.replaceAll((date, ranges) -> {
            String merged = TimeRangeUtils.mergeTimeRanges(String.join(",", ranges));
            return merged.isEmpty() ? new ArrayList<>() : new ArrayList<>(List.of(merged.split(",")));
        }));
    }

    /**
     * 全量先删除当前类型全部日历再新增，增量按类型及编码读取历史后批量整合。
     *
     * @param type          对象类型
     * @param fullRefresh   是否删除当前类型全部日历后重新生成
     * @param objects       对象身份快照
     * @param dates         周期日期
     * @param exceptions    本次异常时间段
     * @param parents       资源与池的映射，池阶段为空
     * @param poolCalendars 已生成的池日历，池阶段为空
     * @return 当前阶段包含历史行的日历
     */
    private Map<Long, Map<LocalDate, ResourceCalendarInstance>> writeCalendars(CalendarObjectType type,
                                                                               boolean fullRefresh,
                                                                               Map<Long, CalendarGenerationDTO> objects,
                                                                               List<LocalDate> dates,
                                                                               Map<Long, Map<LocalDate, List<String>>> exceptions,
                                                                               Map<Long, Long> parents,
                                                                               Map<Long, Map<LocalDate, ResourceCalendarInstance>> poolCalendars) {
        LocalDate start = dates.get(0);
        LocalDate end = dates.get(dates.size() - 1);
        Map<String, Map<LocalDate, ResourceCalendarInstance>> historicalMap = new LinkedHashMap<>();
        // 根据是否全量刷新，判断是否全量删除还是更新和新增
        if (fullRefresh) {
            getBaseMapper().delete(Wrappers.<ResourceCalendarInstance>lambdaQuery()
                    .eq(ResourceCalendarInstance::getObjectType, type.getCode()));
        } else {
            Set<String> codes = objects.values().stream().map(CalendarGenerationDTO::getObjectCode)
                    .collect(Collectors.toSet());
            historicalMap = BatchQueryUtils.query(codes, batch -> getBaseMapper().selectList(
                    Wrappers.<ResourceCalendarInstance>lambdaQuery()
                            .eq(ResourceCalendarInstance::getObjectType, type.getCode())
                            .in(ResourceCalendarInstance::getObjectCode, batch)
                            .between(ResourceCalendarInstance::getCalDate, start, end))).stream()
                    .collect(Collectors.groupingBy(ResourceCalendarInstance::getObjectCode,
                            Collectors.toMap(ResourceCalendarInstance::getCalDate, row -> row)));
        }
        // 统计历史数据
        Map<Long, Map<LocalDate, ResourceCalendarInstance>> historical = new LinkedHashMap<>();
        for (var object : objects.entrySet()) {
            historical.put(object.getKey(), historicalMap.getOrDefault(
                    object.getValue().getObjectCode(), new LinkedHashMap<>()));
        }
        List<ResourceCalendarInstance> inserts = new ArrayList<>();
        List<ResourceCalendarInstance> updates = new ArrayList<>();
        // 先遍历周期时间
        for (LocalDate date : dates) {
            // 在遍历涉及到的资源池或者资源
            objects.forEach((objectId, dto) -> {
                var history = historical.get(objectId);
                var dailyExceptions = exceptions.getOrDefault(objectId, Map.of());
                ResourceCalendarInstance row = history.get(date);
                // 判断当前日期的基准可用时间
                boolean existing = row != null;
                String baseline = existing && !fullRefresh ? row.getGeneratedAt() : "00:00:00-24:00:00";
                // 资源的可用时间需要结合资源所属的资源池的可用时间
                if (type == CalendarObjectType.RESOURCE) {
                    Long parentId = parents.get(objectId);
                    var poolRow = parentId == null ? null : poolCalendars.getOrDefault(parentId, Map.of()).get(date);
                    if (poolRow != null) {
                        String poolAvailable = poolRow.getGeneratedAt();
                        baseline = TimeRangeUtils.mergeTimeRanges(
                                (baseline == null ? "" : baseline) + "," + (poolAvailable == null ? "" : poolAvailable));
                    }
                }
                if (!existing) {
                    row = new ResourceCalendarInstance();
                    row.setStatus(CommonStatus.ENABLED.getCode());
                    history.put(date, row);
                }
                row.setObjectType(type.getCode());
                row.setObjectId(objectId);
                row.setObjectCode(dto.getObjectCode());
                row.setObjectName(dto.getObjectName());
                row.setCalDate(date);
                String available = TimeRangeUtils.subtractTimeRanges(baseline, String.join(",", dailyExceptions.getOrDefault(date, List.of())));
                if (available.length() > 2000) {
                    throw new ServiceException(type.getCode() + "对象" + row.getObjectCode() + "在" + date + "的可用时间段超过2000字符");
                }
                row.setGeneratedAt(available);
                row.setEffectiveAvailableHours(TimeRangeUtils.calculateAvailableTime(available));
                (existing ? updates : inserts).add(row);
                if (inserts.size() >= 500) {
                    getBaseMapper().batchInsert(inserts);
                    inserts.clear();
                }
                if (updates.size() >= 500) {
                    getBaseMapper().batchUpdate(updates);
                    updates.clear();
                }
            });
        }
        if (!inserts.isEmpty()) {
            getBaseMapper().batchInsert(inserts);
        }
        if (!updates.isEmpty()) {
            getBaseMapper().batchUpdate(updates);
        }
        return historical;
    }

    /**
     * 判断日期是否命中规则模式及包含首尾日期的有效范围，月度规则不将不存在的日期挪到月底。
     *
     * @param rule 规则或变更快照
     * @param date 计划周期内的日期
     * @return 是否命中该规则
     */
    private boolean matchesDate(ExceptionCalendarDTO rule, LocalDate date) {
        if (rule.getEffectiveFrom() == null || rule.getEffectiveTo() == null || rule.getRecurrenceType() == null || date.isBefore(rule.getEffectiveFrom()) || date.isAfter(rule.getEffectiveTo())) {
            return false;
        }
        return switch (rule.getRecurrenceType()) {
            case ONCE -> date.equals(rule.getSpecificDate());
            case WEEKLY -> Objects.equals(rule.getWeekDay(), date.getDayOfWeek().getValue());
            case MONTHLY -> Objects.equals(rule.getMonthDay(), date.getDayOfMonth());
        };
    }

    /**
     * 查询当前页面允许访问的主数据。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    @Override
    public List<ResourceCalendarInstanceVO> selectResourceCalendarInstanceList(ResourceCalendarInstanceDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectResourceCalendarInstanceList", () -> getBaseMapper().selectResourceCalendarInstanceList(query));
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
