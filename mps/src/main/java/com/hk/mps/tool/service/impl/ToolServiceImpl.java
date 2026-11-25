package com.hk.mps.tool.service.impl;

import com.hk.mps.tool.convert.ToolConvert;
import com.hk.mps.tool.domain.Tool;
import com.hk.mps.tool.domain.dto.ToolDTO;
import com.hk.mps.tool.domain.vo.ToolVO;
import com.hk.mps.tool.mapper.ToolMapper;
import com.hk.mps.tool.service.IToolService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

/**
 * 模具工装字段校验、编码唯一性及权限查询业务实现。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
@Service
public class ToolServiceImpl extends BaseServiceImpl<ToolMapper, Tool, ToolVO> implements IToolService {

    @Resource
    private ToolConvert toolConvert;

    /**
     * 查询当前页面允许访问的模具工装。
     *
     * @param query 查询条件
     * @return 模具工装响应列表
     */
    @Override
    public List<ToolVO> selectToolList(ToolDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectToolList",
                () -> getBaseMapper().selectToolList(query));
    }

    /**
     * 新增模具工装并由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertTool(ToolDTO dto) {
        Tool entity = toolConvert.toEntity(dto);
        entity.setId(null);
        validateTool(entity, null);
        return save(entity);
    }

    /**
     * 更新存在的模具工装。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTool(ToolDTO dto) {
        Tool original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的模具工装不存在");
        }
        Tool entity = toolConvert.toEntity(dto);
        validateTool(entity, original);
        return getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 统一验证字段、状态和编码唯一性。
     *
     * @param entity 待保存模具工装
     * @param original 原记录，新增时为空
     */
    private void validateTool(Tool entity, Tool original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        var violations = validator.validate(toolConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        ToolVO existing = getBaseMapper().selectByToolCode(entity.getToolCode());
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("模具工装编码已存在");
        }
    }
}
