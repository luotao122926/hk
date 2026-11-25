package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.StandardRoutingConvert;
import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.routing.domain.dto.StandardRoutingDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingVO;
import com.hk.basicdata.routing.mapper.StandardRoutingMapper;
import com.hk.basicdata.routing.service.IStandardRoutingService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

/**
 * 标准工序字段校验、编码唯一性及权限查询业务实现。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@Service
public class StandardRoutingServiceImpl extends BaseServiceImpl<StandardRoutingMapper, StandardRouting, StandardRoutingVO> implements IStandardRoutingService {

    @Resource
    private StandardRoutingConvert standardRoutingConvert;

    /**
     * 查询当前页面允许访问的标准工序。
     *
     * @param query 查询条件
     * @return 标准工序响应列表
     */
    @Override
    public List<StandardRoutingVO> selectStandardRoutingList(StandardRoutingDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectStandardRoutingList",
                () -> getBaseMapper().selectStandardRoutingList(query));
    }

    /**
     * 新增标准工序并由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertStandardRouting(StandardRoutingDTO dto) {
        StandardRouting entity = standardRoutingConvert.toEntity(dto);
        entity.setId(null);
        validateStandardRouting(entity, null);
        return save(entity);
    }

    /**
     * 更新存在的标准工序。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStandardRouting(StandardRoutingDTO dto) {
        StandardRouting original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的标准工序不存在");
        }
        StandardRouting entity = standardRoutingConvert.toEntity(dto);
        validateStandardRouting(entity, original);
        return updateById(entity);
    }

    /**
     * 统一验证字段、状态和编码唯一性。
     *
     * @param entity 待保存标准工序
     * @param original 原记录，新增时为空
     */
    private void validateStandardRouting(StandardRouting entity, StandardRouting original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        var violations = validator.validate(standardRoutingConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        StandardRoutingVO existing = getBaseMapper().selectByStandardRoutingCode(entity.getStandardRoutingCode());
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("标准工序编码已存在");
        }
    }
}
