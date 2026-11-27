package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.RoutingStepConvert;
import com.hk.basicdata.routing.domain.dto.OperationDTO;
import com.hk.basicdata.routing.domain.vo.OperationVO;
import com.hk.basicdata.routing.service.IOperationService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.RoutingStepVO;
import com.hk.basicdata.routing.mapper.RoutingStepMapper;
import com.hk.basicdata.routing.service.IRoutingStepService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import com.hk.basicdata.routing.mapper.OperationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Objects;

/**
 * 工艺路径步骤关联来源校验、路径位置唯一性及权限查询业务实现。
 *
 * @author hk
 * @date 2026-11-27 10:20:00
 */
@Service
public class RoutingStepServiceImpl extends BaseServiceImpl<RoutingStepMapper, RoutingStep, RoutingStepVO> implements IRoutingStepService {

    @Resource
    private RoutingStepConvert routingStepConvert;

    @Resource
    private RoutingMapper routingMapper;

    @Resource
    private OperationMapper operationMapper;

    @Resource
    private IOperationService operationService;

    /**
     * 查询当前页面允许访问的工艺路径步骤。
     *
     * @param query 查询条件
     * @return 工艺路径步骤响应列表
     */
    @Override
    public List<RoutingStepVO> selectRoutingStepList(RoutingStepDTO query) {
        List<RoutingStepVO> rows = queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectRoutingStepList",
                () -> getBaseMapper().selectRoutingStepList(query));
        return invoke(rows, query == null || !query.isSkipDataPermission());
    }

    /**
     * 批量加载步骤对应的工序及其资源池关联，不存在或无权限的工序返回空对象。
     *
     * @param rows 已完成主查询权限过滤的步骤列表
     * @param dataPermission 是否对工序查询执行数据权限过滤
     * @return 完成一对一工序关联的原集合
     */
    @Override
    protected List<RoutingStepVO> invoke(List<RoutingStepVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        List<Long> ids = rows.stream().map(RoutingStepVO::getOperationId).filter(Objects::nonNull).distinct().toList();
        List<OperationVO> operations = BatchQueryUtils.query(ids, batch -> {
            OperationDTO query = new OperationDTO();
            query.setIds(batch);
            query.setSkipDataPermission(!dataPermission);
            return operationService.selectOperationList(query);
        });
        Map<Long, OperationVO> operationsById = operations.stream()
                .collect(Collectors.toMap(OperationVO::getId, operation -> operation));
        rows.forEach(row -> row.setOperation(operationsById.get(row.getOperationId())));
        return rows;
    }

    /**
     * 新增工艺路径步骤并由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertRoutingStep(RoutingStepDTO dto) {
        RoutingStep entity = routingStepConvert.toEntity(dto);
        entity.setId(null);
        validateRoutingStep(entity, null);
        return save(entity);
    }

    /**
     * 更新存在的工艺路径步骤。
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
        validateRoutingStep(entity, original);
        return updateById(entity);
    }

    /**
     * 统一验证关联来源、顺序号、状态和路径位置唯一性。
     *
     * @param entity 待保存工艺路径步骤
     * @param original 原记录，新增时为空
     */
    private void validateRoutingStep(RoutingStep entity, RoutingStep original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        var violations = validator.validate(routingStepConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        var routing = routingMapper.selectById(entity.getRoutingId());
        if (routing == null) {
            throw new ServiceException("关联工艺路径不存在");
        }

        var operation = operationMapper.selectById(entity.getOperationId());
        if (operation == null) {
            throw new ServiceException("关联工序不存在");
        }
        entity.setOperationCode(operation.getOperationCode());
        entity.setOperationName(operation.getOperationName());
        entity.setRoutingCode(routing.getRoutingCode());
        entity.setRoutingName(routing.getRoutingName());
        RoutingStepVO linked = getBaseMapper().selectByPathAndOperation(routingStepConvert.toDto(entity));
        if (linked != null && (original == null || !Objects.equals(linked.getId(), original.getId()))) {
            throw new ServiceException("同一工艺路径不能重复关联相同工序");
        }
        RoutingStepVO existing = getBaseMapper().selectByPathAndSequence(routingStepConvert.toDto(entity));
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("同一工艺路径的顺序号已存在");
        }
    }
}
