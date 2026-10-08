package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.workflow.convert.WorkflowFormVersionConvert;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.dto.WorkflowFormVersionDTO;
import com.hk.workflow.domain.dto.WorkflowFormPublishDTO;
import com.hk.workflow.domain.dto.WorkflowFormVersionQueryDTO;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.form.WorkflowFormSchemaValidator;
import com.hk.workflow.domain.vo.WorkflowFormVersionVO;
import com.hk.workflow.mapper.WorkflowFormVersionMapper;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 工作流表单版本服务实现。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Service
public class WorkflowFormVersionServiceImpl extends BatchServiceImpl<WorkflowFormVersionMapper, WorkflowFormVersion>
        implements IWorkflowFormVersionService {

    private final IWorkflowBusinessDefinitionService businessDefinitionService;
    private final WorkflowFormSchemaValidator schemaValidator;
    private final WorkflowFormVersionConvert formVersionConvert;

    /**
     * 创建工作流表单版本服务。
     *
     * @param businessDefinitionService 业务定义服务
     * @param schemaValidator 表单结构校验器
     * @param formVersionConvert 表单版本模型转换器
     */
    public WorkflowFormVersionServiceImpl(IWorkflowBusinessDefinitionService businessDefinitionService,
                                          WorkflowFormSchemaValidator schemaValidator,
                                          WorkflowFormVersionConvert formVersionConvert) {
        this.businessDefinitionService = businessDefinitionService;
        this.schemaValidator = schemaValidator;
        this.formVersionConvert = formVersionConvert;
    }

    /**
     * 保存并校验表单版本草稿。
     *
     * @param dto 表单版本草稿请求
     * @return 保存后的表单版本
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkflowFormVersionVO saveDraft(WorkflowFormVersionDTO dto) {
        WorkflowBusinessDefinition definition = resolveDefinition(dto);
        if (definition == null) {
            throw new ServiceException("流程定义不存在");
        }
        Long definitionId = definition.getId();
        String normalizedSchema = schemaValidator.normalizeSchema(dto.getFormSchemaJson());
        WorkflowFormVersion entity = findDraft(dto, definitionId);
        if (entity == null) {
            entity = formVersionConvert.toEntity(dto);
            entity.setDefinitionId(definitionId);
            entity.setVersionNo(nextVersionNo(definitionId));
            entity.setVersionStatus(WorkflowVersionStatus.DRAFT.name());
            entity.setVersion(0);
            entity.setFormSchemaJson(normalizedSchema);
            entity.setLayoutJson(dto.getLayoutJson());
            save(entity);
        } else {
            requireDraft(entity, definitionId);
            entity.setFormSchemaJson(normalizedSchema);
            entity.setLayoutJson(dto.getLayoutJson());
            entity.setVersion(dto.getVersion());
            if (!updateById(entity)) {
                throw new ServiceException("表单草稿版本已变化，请刷新后重试");
            }
        }
        return formVersionConvert.toVo(entity);
    }

    /**
     * 分页查询表单设计版本及其流程定义核心字段。
     *
     * @param query 表单版本查询条件
     * @return 表单版本列表
     */
    @Override
    public List<WorkflowFormVersionVO> selectList(WorkflowFormVersionQueryDTO query) {
        if (query == null) {
            return new ArrayList<>();
        }
        if (query.getBusinessType() != null) {
            query.setBusinessType(query.getBusinessType().trim().toUpperCase(Locale.ROOT));
        }
        if (query.getVersionStatus() != null) {
            query.setVersionStatus(query.getVersionStatus().trim().toUpperCase(Locale.ROOT));
        }
        return baseMapper.selectFormVersionList(query);
    }

    /**
     * 校验结构与期望版本后发布表单，保留数据库乐观锁检查。
     *
     * @param dto 表单发布请求
     * @return 已发布表单版本
     * @throws ServiceException 表单状态或版本不允许发布时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkflowFormVersionVO publishDraft(WorkflowFormPublishDTO dto) {
        WorkflowBusinessDefinition definition = findDefinitionByCode(dto.getDefinitionCode());
        if (definition == null) {
            throw new ServiceException("流程定义不存在");
        }
        WorkflowFormVersion form = getOne(new LambdaQueryWrapper<WorkflowFormVersion>()
                .eq(WorkflowFormVersion::getDefinitionId, definition.getId())
                .eq(WorkflowFormVersion::getVersionNo, dto.getVersionNo()));
        if (form == null) {
            throw new ServiceException("表单草稿不存在");
        }
        requireDraft(form, definition.getId());
        if (dto.getVersion() == null || !Objects.equals(dto.getVersion(), form.getVersion())) {
            throw new ServiceException("表单草稿版本已变化，请刷新后重试");
        }
        schemaValidator.validateSchema(form.getFormSchemaJson());
        form.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        form.setPublishedBy(SecurityUtils.getUsername());
        form.setPublishedAt(new Date());
        publishVersion(form);
        return formVersionConvert.toVo(form);
    }

    /**
     * 查询指定流程定义的表单版本列表。
     *
     * @param definitionId 流程定义标识
     * @return 表单版本列表
     */
    @Override
    public List<WorkflowFormVersionVO> selectVersionList(Long definitionId) {
        return list(new LambdaQueryWrapper<WorkflowFormVersion>()
                .eq(WorkflowFormVersion::getDefinitionId, definitionId)
                .orderByDesc(WorkflowFormVersion::getVersionNo))
                .stream().map(formVersionConvert::toVo).toList();
    }

    /**
     * 按流程定义稳定编码查询表单版本列表，避免前端传递雪花主键时发生精度损失。
     *
     * @param definitionCode 流程定义稳定编码
     * @return 表单版本列表
     */
    @Override
    public List<WorkflowFormVersionVO> selectVersionListByDefinitionCode(String definitionCode) {
        WorkflowBusinessDefinition definition = findDefinitionByCode(definitionCode);
        return definition == null ? List.of() : selectVersionList(definition.getId());
    }

    /**
     * 按流程定义稳定编码查询已发布的表单版本列表。
     *
     * @param definitionCode 流程定义稳定编码
     * @return 已发布表单版本列表
     */
    @Override
    public List<WorkflowFormVersionVO> selectPublishedVersionListByDefinitionCode(String definitionCode) {
        WorkflowBusinessDefinition definition = findDefinitionByCode(definitionCode);
        if (definition == null) {
            return List.of();
        }
        return list(new LambdaQueryWrapper<WorkflowFormVersion>()
                .eq(WorkflowFormVersion::getDefinitionId, definition.getId())
                .eq(WorkflowFormVersion::getVersionStatus, WorkflowVersionStatus.PUBLISHED.name())
                .orderByDesc(WorkflowFormVersion::getVersionNo))
                .stream().map(formVersionConvert::toVo).toList();
    }

    /**
     * 查询表单版本详情。
     *
     * @param id 表单版本标识
     * @return 表单版本详情
     */
    @Override
    public WorkflowFormVersionVO selectDetail(Long id) {
        WorkflowFormVersion entity = getById(id);
        if (entity == null) {
            throw new ServiceException("表单版本不存在");
        }
        return formVersionConvert.toVo(entity);
    }

    /**
     * 更新表单版本的发布信息。
     *
     * @param version 待发布表单版本
     */
    @Override
    public void publishVersion(WorkflowFormVersion version) {
        if (!updateById(version)) {
            throw new ServiceException("表单草稿版本已变化，请刷新后重试");
        }
    }

    /**
     * 计算指定流程定义的下一个表单版本号。
     *
     * @param definitionId 流程定义标识
     * @return 下一个表单版本号
     */
    private int nextVersionNo(Long definitionId) {
        WorkflowFormVersion latest = getOne(new LambdaQueryWrapper<WorkflowFormVersion>()
                .eq(WorkflowFormVersion::getDefinitionId, definitionId)
                .orderByDesc(WorkflowFormVersion::getVersionNo)
                .last("limit 1"));
        return latest == null ? 1 : latest.getVersionNo() + 1;
    }

    /**
     * 获取允许修改的表单草稿。
     *
     * @param dto 表单版本草稿请求
     * @param definitionId 流程定义标识
     * @return 表单草稿实体
     */
    private WorkflowFormVersion findDraft(WorkflowFormVersionDTO dto, Long definitionId) {
        WorkflowFormVersion entity = null;
        if (dto.getVersionNo() != null) {
            entity = getOne(new LambdaQueryWrapper<WorkflowFormVersion>()
                    .eq(WorkflowFormVersion::getDefinitionId, definitionId)
                    .eq(WorkflowFormVersion::getVersionNo, dto.getVersionNo())
                    .eq(WorkflowFormVersion::getVersionStatus, WorkflowVersionStatus.DRAFT.name()));
        }
        if (entity == null && dto.getId() != null) {
            entity = getById(dto.getId());
        }
        return entity;
    }

    /**
     * 校验表单草稿属于当前流程定义且仍处于草稿状态。
     *
     * @param entity       表单草稿
     * @param definitionId 流程定义标识
     */
    private void requireDraft(WorkflowFormVersion entity, Long definitionId) {
        if (!definitionId.equals(entity.getDefinitionId())) {
            throw new ServiceException("表单草稿不存在");
        }
        if (!WorkflowVersionStatus.DRAFT.name().equals(entity.getVersionStatus())) {
            throw new ServiceException("已发布表单版本不可修改");
        }
    }

    /**
     * 按主键或稳定编码解析流程定义。
     *
     * @param dto 表单草稿请求
     * @return 流程定义实体
     */
    private WorkflowBusinessDefinition resolveDefinition(WorkflowFormVersionDTO dto) {
        WorkflowBusinessDefinition definition = findDefinitionByCode(dto.getDefinitionCode());
        if (definition == null && dto.getDefinitionId() != null) {
            definition = businessDefinitionService.getById(dto.getDefinitionId());
        }
        return definition;
    }

    /**
     * 按流程定义编码查询流程定义实体。
     *
     * @param definitionCode 流程定义稳定编码
     * @return 流程定义实体
     */
    private WorkflowBusinessDefinition findDefinitionByCode(String definitionCode) {
        if (definitionCode == null || definitionCode.isBlank()) {
            return null;
        }
        return businessDefinitionService.getOne(new LambdaQueryWrapper<WorkflowBusinessDefinition>()
                .eq(WorkflowBusinessDefinition::getDefinitionCode, definitionCode.trim()));
    }

}
