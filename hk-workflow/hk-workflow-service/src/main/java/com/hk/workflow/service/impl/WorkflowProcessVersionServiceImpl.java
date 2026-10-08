package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.workflow.convert.WorkflowProcessVersionConvert;
import com.hk.workflow.domain.WorkflowProcessVersion;
import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.process.WorkflowProcessModelValidator;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;
import com.hk.workflow.domain.vo.WorkflowProcessVersionVO;
import com.hk.workflow.mapper.WorkflowProcessVersionMapper;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowProcessVersionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * 工作流流程版本服务实现。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
@Service
public class WorkflowProcessVersionServiceImpl extends BatchServiceImpl<WorkflowProcessVersionMapper, WorkflowProcessVersion>
        implements IWorkflowProcessVersionService {

    private final IWorkflowBusinessDefinitionService businessDefinitionService;
    private final WorkflowProcessModelValidator processModelValidator;
    private final WorkflowProcessVersionConvert processVersionConvert;

    /**
     * 创建工作流流程版本服务。
     *
     * @param businessDefinitionService 业务定义服务
     * @param processModelValidator 流程设计模型校验器
     * @param processVersionConvert 流程版本模型转换器
     */
    public WorkflowProcessVersionServiceImpl(IWorkflowBusinessDefinitionService businessDefinitionService,
                                             WorkflowProcessModelValidator processModelValidator,
                                             WorkflowProcessVersionConvert processVersionConvert) {
        this.businessDefinitionService = businessDefinitionService;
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
        String businessType = normalizeBusinessType(dto.getBusinessType());
        WorkflowBusinessDefinitionVO binding = businessDefinitionService.selectByBusinessType(businessType);
        if (binding == null) {
            throw new ServiceException("工作流业务类型不存在");
        }
        processModelValidator.validate(dto.getModelJson());
        WorkflowProcessVersion entity;
        if (dto.getId() == null) {
            entity = processVersionConvert.toEntity(dto);
            entity.setBusinessType(businessType);
            entity.setVersionNo(nextVersionNo(businessType));
            entity.setVersionStatus(WorkflowVersionStatus.DRAFT.name());
            entity.setVersion(0);
            entity.setBpmnXml(null);
            save(entity);
        } else {
            entity = requireDraft(dto.getId(), businessType);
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
     * 查询指定业务类型的流程版本列表。
     *
     * @param businessType 业务类型编码
     * @return 流程版本列表
     */
    @Override
    public List<WorkflowProcessVersionVO> selectVersionList(String businessType) {
        return list(new LambdaQueryWrapper<WorkflowProcessVersion>()
                .eq(WorkflowProcessVersion::getBusinessType, normalizeBusinessType(businessType))
                .orderByDesc(WorkflowProcessVersion::getVersionNo))
                .stream().map(processVersionConvert::toVo).toList();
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
     * 计算指定业务类型的下一个流程版本号。
     *
     * @param businessType 业务类型编码
     * @return 下一个流程版本号
     */
    private int nextVersionNo(String businessType) {
        WorkflowProcessVersion latest = getOne(new LambdaQueryWrapper<WorkflowProcessVersion>()
                .eq(WorkflowProcessVersion::getBusinessType, businessType)
                .orderByDesc(WorkflowProcessVersion::getVersionNo)
                .last("limit 1"));
        return latest == null ? 1 : latest.getVersionNo() + 1;
    }

    /**
     * 获取允许修改的流程草稿。
     *
     * @param id 流程版本标识
     * @param businessType 业务类型编码
     * @return 流程草稿实体
     * @throws ServiceException 草稿不存在或已经发布时抛出
     */
    private WorkflowProcessVersion requireDraft(Long id, String businessType) {
        WorkflowProcessVersion entity = getById(id);
        if (entity == null || !businessType.equals(entity.getBusinessType())) {
            throw new ServiceException("流程草稿不存在");
        }
        if (!WorkflowVersionStatus.DRAFT.name().equals(entity.getVersionStatus())) {
            throw new ServiceException("已发布流程版本不可修改");
        }
        return entity;
    }

    /**
     * 规范化业务类型编码。
     *
     * @param businessType 原始业务类型编码
     * @return 大写业务类型编码
     */
    private static String normalizeBusinessType(String businessType) {
        return businessType.trim().toUpperCase(Locale.ROOT);
    }
}
