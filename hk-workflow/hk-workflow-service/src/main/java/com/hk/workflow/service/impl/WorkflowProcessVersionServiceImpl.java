package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.workflow.convert.WorkflowProcessVersionConvert;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.dto.WorkflowProcessVersionQueryDTO;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.process.WorkflowProcessModelValidator;
import com.hk.workflow.domain.vo.WorkflowProcessVersionVO;
import com.hk.workflow.mapper.WorkflowProcessVersionMapper;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * 工作流流程版本服务实现。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Service
public class WorkflowProcessVersionServiceImpl extends BatchServiceImpl<WorkflowProcessVersionMapper, WorkflowProcessVersion>
        implements IWorkflowProcessVersionService {

    private final IWorkflowBusinessDefinitionService businessDefinitionService;
    private final IWorkflowFormVersionService formVersionService;
    private final WorkflowProcessModelValidator processModelValidator;
    private final WorkflowProcessVersionConvert processVersionConvert;

    /**
     * 创建工作流流程版本服务。
     *
     * @param businessDefinitionService 业务定义服务
     * @param formVersionService 表单版本服务
     * @param processModelValidator 流程设计模型校验器
     * @param processVersionConvert 流程版本模型转换器
     */
    public WorkflowProcessVersionServiceImpl(IWorkflowBusinessDefinitionService businessDefinitionService,
                                             IWorkflowFormVersionService formVersionService,
                                             WorkflowProcessModelValidator processModelValidator,
                                             WorkflowProcessVersionConvert processVersionConvert) {
        this.businessDefinitionService = businessDefinitionService;
        this.formVersionService = formVersionService;
        this.processModelValidator = processModelValidator;
        this.processVersionConvert = processVersionConvert;
    }

    /**
     * 保存并校验流程版本草稿。
     *
     * @param dto 流程版本草稿请求
     * @return 保存后的流程版本
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkflowProcessVersionVO saveDraft(WorkflowProcessVersionDTO dto) {
        WorkflowBusinessDefinition definition = resolveDefinition(dto);
        if (definition == null) {
            throw new ServiceException("流程定义不存在");
        }
        Long definitionId = definition.getId();
        WorkflowFormVersion formVersion = dto.getFormVersionNo() != null
                ? formVersionService.getOne(new LambdaQueryWrapper<WorkflowFormVersion>()
                    .eq(WorkflowFormVersion::getDefinitionId, definitionId)
                    .eq(WorkflowFormVersion::getVersionNo, dto.getFormVersionNo()))
                : dto.getFormVersionId() == null ? null : formVersionService.getById(dto.getFormVersionId());
        if (formVersion == null || !definitionId.equals(formVersion.getDefinitionId())) {
            throw new ServiceException("表单版本不存在或不属于当前流程定义");
        }
        processModelValidator.validate(dto.getModelJson());
        WorkflowProcessVersion entity = dto.getVersionNo() != null
                ? getOne(new LambdaQueryWrapper<WorkflowProcessVersion>()
                    .eq(WorkflowProcessVersion::getDefinitionId, definitionId)
                    .eq(WorkflowProcessVersion::getVersionNo, dto.getVersionNo()))
                : dto.getId() == null ? null : getById(dto.getId());
        if ((dto.getVersionNo() != null || dto.getId() != null) && entity == null) {
            throw new ServiceException("流程草稿不存在");
        }
        if (entity == null) {
            entity = processVersionConvert.toEntity(dto);
            entity.setDefinitionId(definitionId);
            entity.setFormVersionId(formVersion.getId());
            entity.setVersionNo(nextVersionNo(definitionId));
            entity.setVersionStatus(WorkflowVersionStatus.DRAFT.name());
            entity.setVersion(0);
            entity.setBpmnXml(null);
            save(entity);
        } else {
            requireDraft(entity, definitionId);
            entity.setFormVersionId(formVersion.getId());
            entity.setModelJson(dto.getModelJson());
            entity.setBpmnXml(null);
            if (dto.getVersion() == null) {
                throw new ServiceException("流程草稿版本不能为空，请刷新后重试");
            }
            entity.setVersion(dto.getVersion());
            if (!updateById(entity)) {
                throw new ServiceException("流程草稿版本已变化，请刷新后重试");
            }
        }
        return processVersionConvert.toVo(entity);
    }

    /**
     * 分页查询实际流程版本数据，由公共分页上下文处理排序和分页。
     *
     * @param query 流程版本查询条件
     * @return 流程版本列表
     */
    @Override
    public List<WorkflowProcessVersionVO> selectList(WorkflowProcessVersionQueryDTO query) {
        if (query.getBusinessType() != null) {
            query.setBusinessType(query.getBusinessType().trim().toUpperCase(Locale.ROOT));
        }
        if (query.getVersionStatus() != null) {
            query.setVersionStatus(query.getVersionStatus().trim().toUpperCase(Locale.ROOT));
        }
        if (query.getCreateTime() != null) {
            query.setCreateTime(query.getCreateTime().trim().replace('T', ' '));
        }
        return baseMapper.selectProcessVersionList(query);
    }

    /**
     * 按稳定编码定位流程定义后查询设计版本。
     *
     * @param definitionCode 流程定义编码
     * @return 流程版本列表
     */
    @Override
    public List<WorkflowProcessVersionVO> selectVersionListByDefinitionCode(String definitionCode) {
        WorkflowBusinessDefinition definition = businessDefinitionService.getOne(
                new LambdaQueryWrapper<WorkflowBusinessDefinition>()
                        .eq(WorkflowBusinessDefinition::getDefinitionCode, definitionCode));
        if (definition == null) {
            throw new ServiceException("流程定义不存在");
        }
        return selectVersionList(definition.getId());
    }

    /**
     * 查询指定流程定义的流程版本列表。
     *
     * @param definitionId 流程定义标识
     * @return 流程版本列表
     */
    @Override
    public List<WorkflowProcessVersionVO> selectVersionList(Long definitionId) {
        return list(new LambdaQueryWrapper<WorkflowProcessVersion>()
                .eq(WorkflowProcessVersion::getDefinitionId, definitionId)
                .orderByDesc(WorkflowProcessVersion::getVersionNo))
                .stream().map(processVersionConvert::toVo).toList();
    }

    /**
     * 查询所有可发起的已发布流程版本。
     *
     * @return 已发布流程版本列表
     */
    @Override
    public List<WorkflowProcessVersionVO> selectPublishedList() {
        return baseMapper.selectPublishedList();
    }

    /**
     * 查询流程版本详情。
     *
     * @param id 流程版本标识
     * @return 流程版本详情
     */
    @Override
    public WorkflowProcessVersionVO selectDetail(Long id) {
        WorkflowProcessVersion entity = getById(id);
        if (entity == null) {
            throw new ServiceException("流程版本不存在");
        }
        return processVersionConvert.toVo(entity);
    }

    /**
     * 更新流程版本的发布信息。
     *
     * @param version 待发布流程版本
     */
    @Override
    public void publishVersion(WorkflowProcessVersion version) {
        if (!updateById(version)) {
            throw new ServiceException("流程草稿版本已变化，请刷新后重试");
        }
    }

    /**
     * 计算指定流程定义的下一个流程版本号。
     *
     * @param definitionId 流程定义标识
     * @return 下一个流程版本号
     */
    private int nextVersionNo(Long definitionId) {
        WorkflowProcessVersion latest = getOne(new LambdaQueryWrapper<WorkflowProcessVersion>()
                .eq(WorkflowProcessVersion::getDefinitionId, definitionId)
                .orderByDesc(WorkflowProcessVersion::getVersionNo)
                .last("limit 1"));
        return latest == null ? 1 : latest.getVersionNo() + 1;
    }

    /**
     * 获取允许修改的流程草稿。
     *
     * @param entity 流程草稿实体
     * @param definitionId 流程定义标识
     * @return 流程草稿实体
     * @throws ServiceException 草稿不存在或已经发布时抛出
     */
    private WorkflowProcessVersion requireDraft(WorkflowProcessVersion entity, Long definitionId) {
        if (entity == null || !definitionId.equals(entity.getDefinitionId())) {
            throw new ServiceException("流程草稿不存在");
        }
        if (!WorkflowVersionStatus.DRAFT.name().equals(entity.getVersionStatus())) {
            throw new ServiceException("已发布流程版本不可修改");
        }
        return entity;
    }

    /**
     * 按稳定编码或内部标识解析流程定义。
     *
     * @param dto 流程草稿请求
     * @return 所属流程定义，不存在时返回空
     */
    private WorkflowBusinessDefinition resolveDefinition(WorkflowProcessVersionDTO dto) {
        if (dto.getDefinitionCode() != null && !dto.getDefinitionCode().isBlank()) {
            return businessDefinitionService.getOne(new LambdaQueryWrapper<WorkflowBusinessDefinition>()
                    .eq(WorkflowBusinessDefinition::getDefinitionCode, dto.getDefinitionCode()));
        }
        return dto.getDefinitionId() == null ? null : businessDefinitionService.getById(dto.getDefinitionId());
    }

}
