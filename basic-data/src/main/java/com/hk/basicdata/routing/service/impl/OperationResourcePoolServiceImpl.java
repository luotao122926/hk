package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.OperationResourcePoolConvert;
import com.hk.basicdata.routing.domain.Operation;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.domain.OperationResourcePool;
import com.hk.basicdata.routing.domain.dto.OperationResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.OperationResourcePoolVO;
import com.hk.basicdata.routing.mapper.OperationMapper;
import com.hk.basicdata.routing.mapper.OperationResourcePoolMapper;
import com.hk.basicdata.routing.service.IOperationResourcePoolService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

/**
 * 工序资源池关联字段、组合唯一性及来源关联校验。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Service
public class OperationResourcePoolServiceImpl extends BaseServiceImpl<OperationResourcePoolMapper, OperationResourcePool, OperationResourcePoolVO> implements IOperationResourcePoolService {

    @Resource
    private OperationResourcePoolConvert operationResourcePoolConvert;

    @Resource
    private OperationMapper operationMapper;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    /**
     * 按页面数据权限查询工序资源池关联。
     *
     * @param query 查询条件
     * @return 工序资源池关联列表
     */
    @Override
    public List<OperationResourcePoolVO> selectOperationResourcePoolList(OperationResourcePoolDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectOperationResourcePoolList",
                () -> getBaseMapper().selectOperationResourcePoolList(query));
    }

    /**
     * 新增工序资源池关联，由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertOperationResourcePool(OperationResourcePoolDTO dto) {
        OperationResourcePool entity = operationResourcePoolConvert.toEntity(dto);
        entity.setId(null);
        validateAssociation(entity, null);
        return save(entity);
    }

    /**
     * 修改已有工序资源池关联。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOperationResourcePool(OperationResourcePoolDTO dto) {
        OperationResourcePool original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的工序资源池关联不存在");
        }
        OperationResourcePool entity = operationResourcePoolConvert.toEntity(dto);
        validateAssociation(entity, original);
        return updateById(entity);
    }

    /**
     * 校验工序、资源池、主备优先级及组合唯一性。
     *
     * @param entity 待保存关联
     * @param original 原记录，新增时为空
     */
    private void validateAssociation(OperationResourcePool entity, OperationResourcePool original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        OperationResourcePoolDTO query = operationResourcePoolConvert.toDto(entity);
        var violations = validator.validate(query);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        OperationResourcePoolVO existing = getBaseMapper().selectByOperationAndPool(query);
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("该工序已关联此资源池");
        }
        Operation operation = operationMapper.selectById(entity.getOperationId());
        if (operation == null) {
            throw new ServiceException("所选工序不存在");
        }
        entity.setOperationCode(operation.getOperationCode());
        entity.setOperationName(operation.getOperationName());
        ResourcePool pool = resourcePoolMapper.selectOne(Wrappers.<ResourcePool>lambdaQuery()
                .eq(ResourcePool::getPoolCode, entity.getPoolCode()));
        if (pool == null) {
            throw new ServiceException("所选资源池不存在");
        }
        entity.setPoolId(pool.getId());
        entity.setPoolCode(pool.getPoolCode());
        entity.setPoolName(pool.getPoolName());
    }
}
