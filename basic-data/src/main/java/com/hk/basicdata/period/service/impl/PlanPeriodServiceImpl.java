package com.hk.basicdata.period.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.basicdata.period.convert.PlanPeriodConvert;
import com.hk.basicdata.period.domain.PlanPeriod;
import com.hk.basicdata.period.domain.dto.PlanPeriodDTO;
import com.hk.basicdata.period.domain.vo.PlanPeriodVO;
import com.hk.basicdata.period.enums.PlanPeriodUnit;
import com.hk.basicdata.period.mapper.PlanPeriodMapper;
import com.hk.basicdata.period.service.IPlanPeriodService;
import com.hk.basicdata.calendar.service.IResourceCalendarInstanceService;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Objects;

/**
 * 全局计划周期服务实现，先冻结后展望，所有区间使用自然日。
 *
 * @author hk
 * @date 2026-11-16 10:00:00
 */
@Service
public class PlanPeriodServiceImpl extends BaseServiceImpl<PlanPeriodMapper, PlanPeriod, PlanPeriodVO>
        implements IPlanPeriodService {

    @Resource
    private PlanPeriodConvert convert;

    @Resource
    private IResourceCalendarInstanceService resourceCalendarService;

    /**
     * 读取当前配置并计算派生边界。
     *
     * @return 当前周期，未配置时为空
     */
    @Override
    public PlanPeriodVO getCurrentPeriod() {
        PlanPeriodVO stored = baseMapper.selectCurrentPeriod();
        if (stored == null) {
            return null;
        }
        PlanPeriodVO result = calculatePeriod(convert.toEntityFromVo(stored));
        result.setUpdateTime(stored.getUpdateTime());
        return result;
    }

    /**
     * 校验配置并返回预览，不读取或修改已有配置。
     *
     * @param dto 周期配置
     * @return 计算后的区间
     */
    @Override
    public PlanPeriodVO previewPeriod(PlanPeriodDTO dto) {
        if (dto == null) {
            throw new ServiceException("计划周期配置不能为空");
        }
        var violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        return calculatePeriod(convert.toEntity(dto));
    }

    /**
     * 通过条件更新检查旧配置并保存单例，首次保存使用雪花主键，唯一约束保护单例。
     *
     * @param dto 周期配置
     * @return 保存后的周期
     */
    @Override
    public PlanPeriodVO savePeriod(PlanPeriodDTO dto) {
        previewPeriod(dto);
        PlanPeriodVO original = baseMapper.selectCurrentPeriod();
        if (!Objects.equals(original == null ? null : original.getUpdateTime(), dto.getExpectedUpdateTime())) {
            throw new ServiceException("计划周期已被其他用户调整，请重新加载后再保存");
        }
        PlanPeriod entity = convert.toEntity(dto);
        entity.setSingletonKey(1);
        entity.setStatus(CommonStatus.ENABLED.getCode());
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        if (original == null) {
            entity.setId(IdWorker.getId(entity));
            entity.setCreateBy(SecurityUtils.getUsername());
            try {
                if (baseMapper.insert(entity) != 1) {
                    throw new ServiceException("保存计划周期失败");
                }
            } catch (DuplicateKeyException exception) {
                throw new ServiceException("计划周期已被其他用户创建，请重新加载后再保存");
            }
        } else {
            Date modifiedAt = new Date(Math.max(System.currentTimeMillis(),
                    Timestamp.valueOf(original.getUpdateTime()).getTime() + 1));
            if (baseMapper.updateCurrentPeriod(entity, modifiedAt, dto.getExpectedUpdateTime()) != 1) {
                throw new ServiceException("保存计划周期失败");
            }
        }
        PlanPeriodVO current = getCurrentPeriod();
        PlanPeriodVO previous = original == null ? null : calculatePeriod(convert.toEntityFromVo(original));
        if (previous == null || !Objects.equals(previous.getStartDate(), current.getStartDate())
                || !Objects.equals(previous.getEndDate(), current.getEndDate())) {
            resourceCalendarService.refreshAllAsync();
        }
        return current;
    }

    /**
     * 顺序计算两个时长，月末不将两段相加后一次计算。
     *
     * @param entity 业务配置
     * @return 包含首尾日期的区间视图
     * @throws ServiceException 结果超出数据库支持的日期范围时抛出
     */
    private PlanPeriodVO calculatePeriod(PlanPeriod entity) {
        try {
            LocalDate start = entity.getStartDate();
            LocalDate outlookStart = PlanPeriodUnit.valueOf(entity.getFrozenUnit()).addTo(start, entity.getFrozenDuration());
            LocalDate endBoundary = PlanPeriodUnit.valueOf(entity.getOutlookUnit()).addTo(outlookStart, entity.getOutlookDuration());
            LocalDate end = endBoundary.minusDays(1);
            if (start.getYear() < 1000 || end.getYear() > 9999 || !endBoundary.isAfter(start)) {
                throw new ServiceException("周期日期必须在1000-01-01至9999-12-31之间");
            }
            PlanPeriodVO result = convert.toVo(entity);
            result.setFrozenStartDate(entity.getFrozenDuration() == 0 ? null : start);
            result.setFrozenEndDate(entity.getFrozenDuration() == 0 ? null : outlookStart.minusDays(1));
            result.setOutlookStartDate(outlookStart);
            result.setEndDate(end);
            result.setFrozenDays(ChronoUnit.DAYS.between(start, outlookStart));
            result.setOutlookDays(ChronoUnit.DAYS.between(outlookStart, endBoundary));
            result.setTotalDays(ChronoUnit.DAYS.between(start, endBoundary));
            return result;
        } catch (DateTimeException | ArithmeticException | IllegalArgumentException exception) {
            throw new ServiceException("周期时长或单位无效，请调整后重试");
        }
    }
}
