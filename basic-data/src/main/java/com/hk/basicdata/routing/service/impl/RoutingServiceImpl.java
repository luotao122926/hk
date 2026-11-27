package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.RoutingConvert;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.RoutingStepVO;
import com.hk.basicdata.routing.service.IRoutingStepService;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;

/**
 * 工艺路径字段校验、编码唯一性及权限查询业务实现。
 *
 * @author hk
 * @date 2026-11-27 09:00:00
 */
@Service
public class RoutingServiceImpl extends BaseServiceImpl<RoutingMapper, Routing, RoutingVO> implements IRoutingService {

    @Resource
    private RoutingConvert routingConvert;

    @Resource
    private IRoutingStepService routingStepService;

    /**
     * 查询当前页面允许访问的工艺路径。
     *
     * @param query 查询条件
     * @return 工艺路径响应列表
     */
    @Override
    public List<RoutingVO> selectRoutingList(RoutingDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectRoutingList",
                () -> getBaseMapper().selectRoutingList(query));
    }

    /**
     * 按主键加载完整工艺路径，仅路径头执行权限校验，子查询跳过权限并按步骤顺序号升序排列。
     *
     * @param routingId 工艺路径主键
     * @return 包含步骤、工序和工序资源池关联的路径，无权限或不存在时返回空
     * @throws ServiceException 工艺路径主键不合法时抛出
     */
    @Override
    public RoutingVO selectRoutingDetailById(Long routingId) {
        if (routingId == null || routingId <= 0) {
            throw new ServiceException("工艺路径主键必须为正整数");
        }
        RoutingDTO query = new RoutingDTO();
        query.setId(routingId);
        List<RoutingVO> rows = selectRoutingList(query);
        if (rows.isEmpty()) {
            return null;
        }
        RoutingVO routing = rows.get(0);
        RoutingStepDTO stepQuery = new RoutingStepDTO();
        stepQuery.setRoutingId(routingId);
        stepQuery.setSkipDataPermission(true);
        List<RoutingStepVO> steps = new ArrayList<>(routingStepService.selectRoutingStepList(stepQuery));
        steps.sort(Comparator.comparing(RoutingStepVO::getSeqNo, Comparator.nullsLast(Comparator.naturalOrder())));
        routing.setRoutingStepList(steps);
        return routing;
    }

    /**
     * 新增工艺路径并由公共持久化逻辑生成默认主键。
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
     * 更新存在的工艺路径。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRouting(RoutingDTO dto) {
        Routing original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的工艺路径不存在");
        }
        Routing entity = routingConvert.toEntity(dto);
        validateRouting(entity, original);
        return updateById(entity);
    }

    /**
     * 统一验证字段、状态和编码唯一性。
     *
     * @param entity 待保存工艺路径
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
            throw new ServiceException("工艺路径编码已存在");
        }
    }
}
