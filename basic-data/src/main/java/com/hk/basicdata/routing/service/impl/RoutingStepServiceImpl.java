package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.RoutingStepConvert;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.RoutingStepVO;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import com.hk.basicdata.routing.mapper.RoutingStepMapper;
import com.hk.basicdata.routing.service.IRoutingStepService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

/**
 * 工艺路径步骤字段、位置唯一性及工序关联校验
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@Service
public class RoutingStepServiceImpl extends BaseServiceImpl<RoutingStepMapper, RoutingStep, RoutingStepVO> implements IRoutingStepService {

    @Resource
    private RoutingStepConvert routingStepConvert;

    @Resource
    private RoutingMapper routingMapper;

    /**
     * 按页面数据权限查询路径步骤。
     *
     * @param query 查询条件
     * @return 路径步骤列表
     */
    @Override
    public List<RoutingStepVO> selectRoutingStepList(RoutingStepDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectRoutingStepList",
                () -> getBaseMapper().selectRoutingStepList(query));
    }

    /**
     * 新增路径步骤，由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertRoutingStep(RoutingStepDTO dto) {
        RoutingStep entity = routingStepConvert.toEntity(dto);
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
    public boolean updateRoutingStep(RoutingStepDTO dto) {
        RoutingStep original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的工艺路径步骤不存在");
        }
        RoutingStep entity = routingStepConvert.toEntity(dto);
        validateStep(entity, original);
        return updateById(entity);
    }

    /**
     * 校验路径编号、顺序号、唯一位置及工序引用。
     *
     * @param entity 待保存步骤
     * @param original 原记录，新增时为空
     */
    private void validateStep(RoutingStep entity, RoutingStep original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        RoutingStepDTO query = routingStepConvert.toDto(entity);
        var violations = validator.validate(query);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        RoutingStepVO existing = getBaseMapper().selectByPathAndSequence(query);
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("同一工艺路径内顺序号已存在");
        }
        Routing routing = routingMapper.selectById(entity.getRoutingId());
        if (routing == null) {
            throw new ServiceException("所选工序不存在");
        }
        entity.setRoutingCode(routing.getRoutingCode());
        entity.setRoutingName(routing.getRoutingName());
    }
}
