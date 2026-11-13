package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.workflow.constant.WorkflowPersistenceConstants;
import com.hk.workflow.convert.WorkflowProcessVersionConvert;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessPublishDTO;
import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.dto.WorkflowProcessVersionQueryDTO;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.process.WorkflowProcessModelValidator;
import com.hk.workflow.domain.vo.WorkflowProcessVersionVO;
import com.hk.workflow.flowable.FlowableBpmnGenerator;
import com.hk.workflow.flowable.FlowableEngineAdapter;
import com.hk.workflow.flowable.FlowableEngineAdapter.WorkflowDeployment;
import com.hk.workflow.mapper.WorkflowProcessVersionMapper;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * 工作流流程版本服务实现。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Service
public class WorkflowProcessVersionServiceImpl extends BaseServiceImpl<WorkflowProcessVersionMapper, WorkflowProcessVersion, WorkflowProcessVersionVO>
        implements IWorkflowProcessVersionService {

    private final IWorkflowBusinessDefinitionService businessDefinitionService;
    private final WorkflowProcessModelValidator processModelValidator;
    private final WorkflowProcessVersionConvert processVersionConvert;
    private final FlowableEngineAdapter engineAdapter;
    private final FlowableBpmnGenerator bpmnGenerator;

    /**
     * 创建工作流流程版本服务。
     *
     * @param businessDefinitionService 业务定义服务
     * @param processModelValidator     流程设计模型校验器
     * @param processVersionConvert     流程版本模型转换器
     * @param engineAdapter             Flowable 引擎适配器
     * @param bpmnGenerator             服务端 BPMN 生成器
     */
    public WorkflowProcessVersionServiceImpl(IWorkflowBusinessDefinitionService businessDefinitionService,
                                             WorkflowProcessModelValidator processModelValidator,
                                             WorkflowProcessVersionConvert processVersionConvert,
                                             FlowableEngineAdapter engineAdapter,
                                             FlowableBpmnGenerator bpmnGenerator) {
        this.businessDefinitionService = businessDefinitionService;
        this.processModelValidator = processModelValidator;
        this.processVersionConvert = processVersionConvert;
        this.engineAdapter = engineAdapter;
        this.bpmnGenerator = bpmnGenerator;
    }

    /**
     * 保存流程草稿；编辑已发布画布时创建新草稿，保留历史申请引用的模型。
     *
     * @param dto 流程版本草稿请求
     * @return 保存后的流程版本
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkflowProcessVersionVO saveDraft(WorkflowProcessVersionDTO dto) {
        WorkflowBusinessDefinition definition = null;
        if (dto.getDefinitionCode() != null && !dto.getDefinitionCode().isBlank()) {
            definition = businessDefinitionService.getOne(new LambdaQueryWrapper<WorkflowBusinessDefinition>()
                    .eq(WorkflowBusinessDefinition::getDefinitionCode, dto.getDefinitionCode()));
        } else if (dto.getDefinitionId() != null) {
            definition = businessDefinitionService.getById(dto.getDefinitionId());
        }
        if (definition == null) {
            throw new ServiceException("流程定义不存在");
        }
        Long definitionId = definition.getId();
        if (businessDefinitionService.selectByIdForUpdate(definitionId) == null) {
            throw new ServiceException("流程定义不存在");
        }
        processModelValidator.validate(dto.getModelJson());
        WorkflowProcessVersion entity = null;
        if (dto.getVersionNo() != null) {
            entity = getOne(new LambdaQueryWrapper<WorkflowProcessVersion>()
                    .eq(WorkflowProcessVersion::getDefinitionId, definitionId)
                    .eq(WorkflowProcessVersion::getVersionNo, dto.getVersionNo())
                    .last("for update"));
        } else if (dto.getId() != null) {
            entity = getOne(new LambdaQueryWrapper<WorkflowProcessVersion>()
                    .eq(WorkflowProcessVersion::getId, dto.getId()).last("for update"));
        }
        if ((dto.getVersionNo() != null || dto.getId() != null) && entity == null) {
            throw new ServiceException("流程草稿不存在");
        }
        if (entity != null) {
            if (!definitionId.equals(entity.getDefinitionId())) {
                throw new ServiceException("流程草稿不存在");
            }
            if (!WorkflowVersionStatus.DRAFT.name().equals(entity.getVersionStatus())
                    && !WorkflowVersionStatus.PUBLISHED.name().equals(entity.getVersionStatus())) {
                throw new ServiceException("已替代流程版本不可修改，请打开当前发布版本");
            }
            if (dto.getVersion() == null || !Objects.equals(dto.getVersion(), entity.getVersion())) {
                throw new ServiceException("流程版本已变化，请刷新后重试");
            }
        }
        if (entity == null || WorkflowVersionStatus.PUBLISHED.name().equals(entity.getVersionStatus())) {
            entity = processVersionConvert.toEntity(dto);
            entity.setId(null);
            entity.setDefinitionId(definitionId);
            WorkflowProcessVersion latest = getOne(new LambdaQueryWrapper<WorkflowProcessVersion>()
                    .eq(WorkflowProcessVersion::getDefinitionId, definitionId)
                    .orderByDesc(WorkflowProcessVersion::getVersionNo)
                    .last("limit 1 for update"));
            entity.setVersionNo(latest == null ? WorkflowPersistenceConstants.INITIAL_PROCESS_VERSION : latest.getVersionNo() + 1);
            entity.setVersionStatus(WorkflowVersionStatus.DRAFT.name());
            entity.setVersion(WorkflowPersistenceConstants.INITIAL_OPTIMISTIC_VERSION);
            entity.setBpmnXml(null);
            if (!save(entity)) {
                throw new ServiceException("流程草稿保存失败");
            }
        } else {
            entity.setModelJson(dto.getModelJson());
            entity.setBpmnXml(null);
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
     * 查询指定业务类型当前生效的已发布流程版本。
     *
     * @param businessType 工作流业务类型
     * @return 当前生效流程版本
     */
    @Override
    public WorkflowProcessVersion selectCurrentPublishedByBusinessType(String businessType) {
        return baseMapper.selectCurrentPublishedByBusinessType(businessType);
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
     * 原子发布流程画布并发布当前版本的流程模型。
     *
     * @param dto 流程版本发布请求
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(WorkflowProcessPublishDTO dto) {
        WorkflowProcessVersion process;
        if (dto.definitionCode() != null && !dto.definitionCode().isBlank() && dto.versionNo() != null) {
            WorkflowBusinessDefinition owner = businessDefinitionService.getOne(
                    new LambdaQueryWrapper<WorkflowBusinessDefinition>()
                            .eq(WorkflowBusinessDefinition::getDefinitionCode, dto.definitionCode()));
            process = owner == null ? null : getOne(new LambdaQueryWrapper<WorkflowProcessVersion>()
                    .eq(WorkflowProcessVersion::getDefinitionId, owner.getId())
                    .eq(WorkflowProcessVersion::getVersionNo, dto.versionNo()));
        } else {
            process = dto.processVersionId() == null ? null : getById(dto.processVersionId());
        }
        if (process == null || !WorkflowVersionStatus.DRAFT.name().equals(process.getVersionStatus())) {
            throw new ServiceException("只能发布流程草稿版本");
        }
        WorkflowBusinessDefinition definition = businessDefinitionService.selectByIdForUpdate(process.getDefinitionId());
        if (definition == null) {
            throw new ServiceException("流程定义不存在");
        }
        process = getOne(new LambdaQueryWrapper<WorkflowProcessVersion>()
                .eq(WorkflowProcessVersion::getId, process.getId()).last("for update"));
        if (process == null || !WorkflowVersionStatus.DRAFT.name().equals(process.getVersionStatus())) {
            throw new ServiceException("只能发布流程草稿版本");
        }
        if (!Objects.equals(dto.processVersion(), process.getVersion())) {
            throw new ServiceException("流程版本已变化，请刷新后重试");
        }
        processModelValidator.validateForPublish(process.getModelJson(), definition.getBusinessType());
        String bpmnXml = bpmnGenerator.generate(definition.getDefinitionCode(), process.getVersionNo(),
                process.getModelJson());
        process.setBpmnXml(bpmnXml);
        WorkflowDeployment deployment = engineAdapter.deploy(
                definition.getDefinitionCode(), process.getVersionNo(), bpmnXml);
        process.setVersionStatus(WorkflowVersionStatus.PUBLISHED.name());
        process.setDeploymentId(deployment.deploymentId());
        process.setProcessDefinitionId(deployment.processDefinitionId());
        process.setPublishedBy(SecurityUtils.getUsername());
        process.setPublishedAt(new Date());
        baseMapper.supersedePublishedVersions(definition.getBusinessType(), process.getId(),
                WorkflowVersionStatus.SUPERSEDED.name());
        if (!updateById(process)) {
            throw new ServiceException("流程草稿版本已变化，请刷新后重试");
        }
    }


}
