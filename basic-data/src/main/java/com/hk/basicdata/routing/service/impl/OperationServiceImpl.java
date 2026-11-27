package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.OperationConvert;
import com.hk.basicdata.routing.domain.dto.OperationResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.OperationResourcePoolVO;
import com.hk.basicdata.routing.service.IOperationResourcePoolService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.basicdata.routing.domain.Operation;
import com.hk.basicdata.routing.domain.dto.OperationDTO;
import com.hk.basicdata.routing.domain.vo.OperationVO;
import com.hk.basicdata.routing.mapper.OperationMapper;
import com.hk.basicdata.routing.service.IOperationService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Objects;

/**
 * 工序字段校验、编码唯一性及权限查询业务实现。
 *
 * @author hk
 * @date 2026-11-27 11:15:00
 */
@Service
public class OperationServiceImpl extends BaseServiceImpl<OperationMapper, Operation, OperationVO> implements IOperationService {

    @Resource
    private OperationConvert operationConvert;

    @Resource
    private IOperationResourcePoolService operationResourcePoolService;

    /**
     * 查询当前页面允许访问的工序。
     *
     * @param query 查询条件
     * @return 工序响应列表
     */
    @Override
    public List<OperationVO> selectOperationList(OperationDTO query) {
        List<OperationVO> rows = queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectOperationList",
                () -> getBaseMapper().selectOperationList(query));
        return invoke(rows, query == null || !query.isSkipDataPermission());
    }

    /**
     * 批量组装工序资源池关联，保留主查询集合及分页信息。
     *
     * @param rows 已完成主查询权限过滤的工序列表
     * @param dataPermission 是否对资源池关联查询执行数据权限过滤
     * @return 完成子列表填充的原集合
     */
    @Override
    protected List<OperationVO> invoke(List<OperationVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        List<Long> ids = rows.stream().map(OperationVO::getId).filter(Objects::nonNull).distinct().toList();
        List<OperationResourcePoolVO> pools = BatchQueryUtils.query(ids, batch -> {
            OperationResourcePoolDTO query = new OperationResourcePoolDTO();
            query.setOperationIds(batch);
            query.setSkipDataPermission(!dataPermission);
            return operationResourcePoolService.selectOperationResourcePoolList(query);
        });
        Map<Long, List<OperationResourcePoolVO>> poolsByOperation = pools.stream()
                .collect(Collectors.groupingBy(OperationResourcePoolVO::getOperationId));
        rows.forEach(row -> row.setOperationResourcePoolList(poolsByOperation.getOrDefault(row.getId(), List.of())));
        return rows;
    }

    /**
     * 新增工序并由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertOperation(OperationDTO dto) {
        Operation entity = operationConvert.toEntity(dto);
        entity.setId(null);
        validateOperation(entity, null);
        return save(entity);
    }

    /**
     * 更新存在的工序。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOperation(OperationDTO dto) {
        Operation original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的工序不存在");
        }
        Operation entity = operationConvert.toEntity(dto);
        validateOperation(entity, original);
        return updateById(entity);
    }

    /**
     * 统一验证字段、状态和编码唯一性。
     *
     * @param entity 待保存工序
     * @param original 原记录，新增时为空
     */
    private void validateOperation(Operation entity, Operation original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        var violations = validator.validate(operationConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        OperationVO existing = getBaseMapper().selectByOperationCode(entity.getOperationCode());
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("工序编码已存在");
        }
    }
}
