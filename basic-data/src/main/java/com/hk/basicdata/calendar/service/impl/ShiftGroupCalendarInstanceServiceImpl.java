package com.hk.basicdata.calendar.service.impl;

import com.hk.basicdata.calendar.convert.ShiftGroupCalendarInstanceConvert;
import com.hk.basicdata.calendar.domain.ShiftGroupCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ShiftGroupCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftGroupCalendarInstanceVO;
import com.hk.basicdata.calendar.mapper.ShiftGroupCalendarInstanceMapper;
import com.hk.basicdata.calendar.mapper.ShiftRuleMapper;
import com.hk.basicdata.calendar.service.IShiftGroupCalendarInstanceService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.math.BigDecimal;
import com.hk.basicdata.calendar.utils.TimeRangeUtils;

/**
 * 班组日历实例业务实现。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Service
public class ShiftGroupCalendarInstanceServiceImpl extends BaseServiceImpl<ShiftGroupCalendarInstanceMapper, ShiftGroupCalendarInstance, ShiftGroupCalendarInstanceVO> implements IShiftGroupCalendarInstanceService {

    @Resource
    private ShiftGroupCalendarInstanceConvert converter;

    @Resource
    private ShiftRuleMapper shiftRuleMapper;

    /**
     * 查询当前页面允许访问的主数据。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    @Override
    public List<ShiftGroupCalendarInstanceVO> selectShiftGroupCalendarInstanceList(ShiftGroupCalendarInstanceDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectShiftGroupCalendarInstanceList",
                () -> getBaseMapper().selectShiftGroupCalendarInstanceList(query));
    }

    /**
     * 按业务唯一键保存班组日历，已存在则更新，否则新增。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertShiftGroupCalendarInstance(ShiftGroupCalendarInstanceDTO dto) {
        return saveByCalendarKey(dto);
    }

    /**
     * 按业务唯一键保存班组日历，未匹配时新增，不使用传入主键定位。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateShiftGroupCalendarInstance(ShiftGroupCalendarInstanceDTO dto) {
        return saveByCalendarKey(dto);
    }

    /**
     * 根据业务唯一键确定实际写入记录，并统一执行字段与关联校验。
     *
     * @param dto 业务数据，主键由唯一键匹配结果确定
     * @return 是否保存成功
     */
    private boolean saveByCalendarKey(ShiftGroupCalendarInstanceDTO dto) {
        ShiftGroupCalendarInstance entity = converter.toEntity(dto);
        var existing = getBaseMapper().selectByCalendarKey(dto);
        entity.setId(existing == null ? null : existing.getId());
        ShiftGroupCalendarInstance original = existing == null ? null : getById(existing.getId());
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        normalizeAvailableTime(entity);
        validateInstance(entity);
        return existing == null ? save(entity) : getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 校验规则存在性与日历实例字段。
     *
     * @param entity 待持久化数据
     * @throws ServiceException 关联不存在或字段不合法时抛出
     */
    private void validateInstance(ShiftGroupCalendarInstance entity) {
        if (entity.getShiftRuleId() == null || shiftRuleMapper.selectById(entity.getShiftRuleId()) == null) {
            throw new ServiceException("班次规则不存在");
        }
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
    }
    /**
     * 累计同一天内逗号分隔的可用时间段，换算为小时并保留六位小数。
     * 重叠、包含或首尾相接的区间合并后计时，空内容表示不可用。
     * 不允许跨日、零时长或缺失秒的时间格式。
     *
     * @param generatedAt 可用时间段，格式为 HH:mm:ss-HH:mm:ss，多段以英文逗号分隔
     * @return 累计可用小时数，四舍五入保留六位小数
     * @throws ServiceException 时间格式或区间顺序校验失败时抛出
     */
    @Override
    public BigDecimal calculateEffectiveAvailableHours(String generatedAt) {
        return TimeRangeUtils.calculateAvailableTime(generatedAt);
    }

    /**
     * 合并并排序当天可用时间段，同时回写规范化文本与累计小时数。
     *
     * @param item 待处理的日历实例
     * @throws ServiceException 时间格式或区间顺序不合法时抛出
     */
    @Override
    public void normalizeAvailableTime(ShiftGroupCalendarInstance item) {
        String merged = TimeRangeUtils.mergeTimeRanges(item.getGeneratedAt());
        item.setGeneratedAt(merged);
        item.setEffectiveAvailableHours(TimeRangeUtils.calculateAvailableTime(merged));
    }
}
