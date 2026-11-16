package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.RoutingConvert;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.dto.RoutingDTO;
import com.hk.basicdata.routing.domain.vo.RoutingVO;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import com.hk.basicdata.routing.service.IRoutingService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

/**
 * 工序字段校验、编码唯一性及权限查询业务实现。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@Service
public class RoutingServiceImpl extends BaseServiceImpl<RoutingMapper, Routing, RoutingVO> implements IRoutingService {

    @Resource
    private RoutingConvert routingConvert;

    /**
     * 查询当前页面允许访问的工序。
     *
     * @param query 查询条件
     * @return 工序响应列表
     */
    @Override
    public List<RoutingVO> selectRoutingList(RoutingDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectRoutingList",
                () -> getBaseMapper().selectRoutingList(query));
    }

    /**
     * 新增工序并由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertRouting(RoutingDTO dto) {
        Routing entity = routingConvert.toEntity(dto);
        entity.setId(null);
        validateRouting(entity, null);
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
    public boolean updateRouting(RoutingDTO dto) {
        Routing original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的工序不存在");
        }
        Routing entity = routingConvert.toEntity(dto);
        validateRouting(entity, original);
        return updateById(entity);
    }

    /**
     * 统一验证字段、状态和编码唯一性。
     *
     * @param entity 待保存工序
     * @param original 原记录，新增时为空
     */
    private void validateRouting(Routing entity, Routing original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        var violations = validator.validate(routingConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        RoutingVO existing = getBaseMapper().selectByRoutingCode(entity.getRoutingCode());
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("工序编码已存在");
        }
    }
}
