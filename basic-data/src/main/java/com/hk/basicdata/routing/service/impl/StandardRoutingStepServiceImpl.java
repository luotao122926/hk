package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.StandardRoutingStepConvert;
import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.routing.domain.StandardRoutingStep;
import com.hk.basicdata.routing.domain.dto.StandardRoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingStepVO;
import com.hk.basicdata.routing.mapper.StandardRoutingMapper;
import com.hk.basicdata.routing.mapper.StandardRoutingStepMapper;
import com.hk.basicdata.routing.service.IStandardRoutingStepService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

/**
 * 标准工艺路径步骤字段、位置唯一性及标准工序关联校验
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@Service
public class StandardRoutingStepServiceImpl extends BaseServiceImpl<StandardRoutingStepMapper, StandardRoutingStep, StandardRoutingStepVO> implements IStandardRoutingStepService {

    @Resource
    private StandardRoutingStepConvert standardRoutingStepConvert;

    @Resource
    private StandardRoutingMapper standardRoutingMapper;

    /**
     * 按页面数据权限查询路径步骤。
     *
     * @param query 查询条件
     * @return 路径步骤列表
     */
    @Override
    public List<StandardRoutingStepVO> selectStandardRoutingStepList(StandardRoutingStepDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectStandardRoutingStepList",
                () -> getBaseMapper().selectStandardRoutingStepList(query));
    }

    /**
     * 新增路径步骤，由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertStandardRoutingStep(StandardRoutingStepDTO dto) {
        StandardRoutingStep entity = standardRoutingStepConvert.toEntity(dto);
        entity.setId(null);
        validateStep(entity, null);
        return save(entity);
    }

    /**
     * 修改已有路径步骤。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStandardRoutingStep(StandardRoutingStepDTO dto) {
        StandardRoutingStep original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的标准工艺路径步骤不存在");
        }
        StandardRoutingStep entity = standardRoutingStepConvert.toEntity(dto);
        validateStep(entity, original);
        return updateById(entity);
    }

    /**
     * 校验路径编号、顺序号、唯一位置及标准工序引用。
     *
     * @param entity 待保存步骤
     * @param original 原记录，新增时为空
     */
    private void validateStep(StandardRoutingStep entity, StandardRoutingStep original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        StandardRoutingStepDTO query = standardRoutingStepConvert.toDto(entity);
        var violations = validator.validate(query);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        StandardRoutingStepVO existing = getBaseMapper().selectByPathAndSequence(query);
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("同一标准工艺路径内顺序号已存在");
        }
        StandardRouting standardRouting = standardRoutingMapper.selectById(entity.getStandardRoutingId());
        if (standardRouting == null) {
            throw new ServiceException("所选标准工序不存在");
        }
        entity.setStandardRoutingCode(standardRouting.getStandardRoutingCode());
        entity.setStandardRoutingName(standardRouting.getStandardRoutingName());
    }
}
