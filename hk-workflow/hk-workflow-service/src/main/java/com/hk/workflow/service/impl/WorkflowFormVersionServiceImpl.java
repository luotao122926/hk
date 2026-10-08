package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.workflow.convert.WorkflowFormVersionConvert;
import com.hk.workflow.domain.WorkflowFormVersion;
import com.hk.workflow.domain.dto.WorkflowFormVersionDTO;
import com.hk.workflow.domain.enums.WorkflowVersionStatus;
import com.hk.workflow.domain.form.WorkflowFormSchemaValidator;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;
import com.hk.workflow.domain.vo.WorkflowFormVersionVO;
import com.hk.workflow.mapper.WorkflowFormVersionMapper;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import com.hk.workflow.service.IWorkflowFormVersionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * 工作流表单版本服务实现。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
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
        String businessType = normalizeBusinessType(dto.getBusinessType());
        WorkflowBusinessDefinitionVO binding = businessDefinitionService.selectByBusinessType(businessType);
        if (binding == null) {
            throw new ServiceException("工作流业务类型不存在");
        }
        String normalizedSchema = schemaValidator.normalizeSchema(dto.getFormSchemaJson());
        WorkflowFormVersion entity;
        if (dto.getId() == null) {
            entity = formVersionConvert.toEntity(dto);
            entity.setBusinessType(businessType);
            entity.setVersionNo(nextVersionNo(businessType));
            entity.setVersionStatus(WorkflowVersionStatus.DRAFT.name());
            entity.setVersion(0);
            entity.setFormSchemaJson(normalizedSchema);
            entity.setLayoutJson(dto.getLayoutJson());
            save(entity);
        } else {
            entity = requireDraft(dto.getId(), businessType);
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
     * 查询指定业务类型的表单版本列表。
     *
     * @param businessType 业务类型编码
     * @return 表单版本列表
     */
    @Override
    public List<WorkflowFormVersionVO> selectVersionList(String businessType) {
        return list(new LambdaQueryWrapper<WorkflowFormVersion>()
                .eq(WorkflowFormVersion::getBusinessType, normalizeBusinessType(businessType))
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
     * 计算指定业务类型的下一个表单版本号。
     *
     * @param businessType 业务类型编码
     * @return 下一个表单版本号
     */
    private int nextVersionNo(String businessType) {
        WorkflowFormVersion latest = getOne(new LambdaQueryWrapper<WorkflowFormVersion>()
                .eq(WorkflowFormVersion::getBusinessType, businessType)
                .orderByDesc(WorkflowFormVersion::getVersionNo)
                .last("limit 1"));
        return latest == null ? 1 : latest.getVersionNo() + 1;
    }

    /**
     * 获取允许修改的表单草稿。
     *
     * @param id 表单版本标识
     * @param businessType 业务类型编码
     * @return 表单草稿实体
     * @throws ServiceException 草稿不存在或已经发布时抛出
     */
    private WorkflowFormVersion requireDraft(Long id, String businessType) {
        WorkflowFormVersion entity = getById(id);
        if (entity == null || !businessType.equals(entity.getBusinessType())) {
            throw new ServiceException("表单草稿不存在");
        }
        if (!WorkflowVersionStatus.DRAFT.name().equals(entity.getVersionStatus())) {
            throw new ServiceException("已发布表单版本不可修改");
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
