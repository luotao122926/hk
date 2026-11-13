package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.workflow.constant.WorkflowPersistenceConstants;
import com.hk.workflow.convert.WorkflowBusinessDefinitionConvert;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.dto.WorkflowBusinessDefinitionDTO;
import com.hk.workflow.domain.enums.WorkflowBusinessTypeEnum;
import com.hk.workflow.domain.enums.WorkflowExtensionService;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;
import com.hk.workflow.mapper.WorkflowBusinessDefinitionMapper;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * 工作流业务定义服务实现。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Service
public class WorkflowBusinessDefinitionServiceImpl
        extends BaseServiceImpl<WorkflowBusinessDefinitionMapper, WorkflowBusinessDefinition, WorkflowBusinessDefinitionVO>
        implements IWorkflowBusinessDefinitionService {

    private final WorkflowBusinessDefinitionConvert businessDefinitionConvert;

    @Resource
    private Validator validator;

    /**
     * 创建工作流业务类型服务。
     *
     * @param businessDefinitionConvert 业务定义模型转换器
     */
    public WorkflowBusinessDefinitionServiceImpl(WorkflowBusinessDefinitionConvert businessDefinitionConvert) {
        this.businessDefinitionConvert = businessDefinitionConvert;
    }

    /**
     * 校验业务类型绑定的扩展服务是否受后端支持。
     *
     * @param extensionService 扩展服务稳定编码
     * @throws ServiceException 扩展服务不受支持时抛出
     */
    private static void validateExtensionService(String extensionService) {
        if (!WorkflowExtensionService.supports(extensionService)) {
            throw new ServiceException("扩展服务不受支持: " + extensionService);
        }
    }

    /**
     * 校验业务类型编码是否属于工作流后端枚举。
     *
     * @param businessType 业务类型编码
     * @throws ServiceException 编码为空或不受支持时抛出
     */
    private static void validateBusinessType(String businessType) {
        if (businessType == null || businessType.isBlank()) {
            throw new ServiceException("业务类型编码不能为空");
        }
        if (!WorkflowBusinessTypeEnum.supports(businessType)) {
            throw new ServiceException("业务类型编码不受支持: " + businessType);
        }
    }

    /**
     * 将稳定编码规范化为大写。
     *
     * @param value 原始编码
     * @return 规范化后的编码
     */
    private static String normalizeUpper(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * 将稳定编码规范化为小写。
     *
     * @param value 原始编码
     * @return 规范化后的编码
     */
    private static String normalizeLower(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 按条件查询业务类型。
     *
     * @param query 查询条件
     * @return 业务类型列表
     */
    @Override
    public List<WorkflowBusinessDefinitionVO> selectList(WorkflowBusinessDefinitionDTO query) {
        if (query != null && query.getBusinessType() != null && !query.getBusinessType().isBlank()) {
            query.setBusinessType(normalizeUpper(query.getBusinessType()));
        }
        return baseMapper.selectWorkflowBusinessDefinitionList(query);
    }

    /**
     * 查询业务类型详情。
     *
     * @param id 记录标识
     * @return 业务类型详情
     */
    @Override
    public WorkflowBusinessDefinitionVO selectDetail(Long id) {
        return baseMapper.selectWorkflowBusinessDefinitionById(id);
    }

    /**
     * 查询并锁定业务定义，保证同一业务类型的发布操作串行执行。
     *
     * @param id 业务类型记录标识
     * @return 被锁定的业务定义，不存在时返回空
     */
    @Override
    public WorkflowBusinessDefinition selectByIdForUpdate(Long id) {
        return baseMapper.selectByIdForUpdate(id);
    }

    /**
     * 新增业务类型。
     *
     * @param dto 业务类型请求
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createBusinessDefinition(WorkflowBusinessDefinitionDTO dto) {
        WorkflowBusinessDefinition entity = businessDefinitionConvert.toEntity(dto);
        entity.setBusinessType(normalizeUpper(entity.getBusinessType()));
        entity.setDefinitionCode(normalizeLower(entity.getDefinitionCode()));
        entity.setExtensionService(normalizeLower(entity.getExtensionService()));
        entity.setIcon(dto.getIcon() == null ? "" : dto.getIcon().trim());
        validateBusinessType(entity.getBusinessType());
        validateExtensionService(entity.getExtensionService());
        validateUnique(entity);
        entity.setVersion(0);
        if (entity.getStatus() == null) {
            entity.setStatus(CommonStatus.ENABLED.getCode());
        }
        entity.setCreateBy(SecurityUtils.getUsername());
        return save(entity);
    }

    /**
     * 修改业务类型。
     *
     * @param dto 业务类型请求
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBusinessDefinition(WorkflowBusinessDefinitionDTO dto) {
        WorkflowBusinessDefinition entity = businessDefinitionConvert.toEntity(dto);
        WorkflowBusinessDefinition existing = dto.getId() == null ? null : getById(dto.getId());
        if (existing == null) {
            throw new ServiceException("工作流业务类型不存在");
        }
        entity.setBusinessType(existing.getBusinessType());
        entity.setDefinitionCode(existing.getDefinitionCode());
        entity.setIcon(dto.getIcon() == null ? existing.getIcon() : dto.getIcon().trim());
        entity.setStatus(existing.getStatus());
        entity.setExtensionService(normalizeLower(entity.getExtensionService()));
        entity.setUpdateBy(SecurityUtils.getUsername());
        validateBusinessType(entity.getBusinessType());
        validateExtensionService(entity.getExtensionService());
        if (!updateById(entity)) {
            throw new ServiceException("业务类型版本已变化，请刷新后重试");
        }
        return true;
    }

    /**
     * 修改业务类型状态。
     *
     * @param id      记录标识
     * @param status  状态
     * @param version 期望版本
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long id, String status, Integer version) {
        if (status == null) {
            throw new ServiceException("业务类型状态不能为空");
        }
        var violations = validator.validateValue(WorkflowBusinessDefinition.class, "status", status);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if (id == null || version == null) {
            throw new ServiceException("业务类型标识和版本不能为空");
        }
        boolean updated = update(new LambdaUpdateWrapper<WorkflowBusinessDefinition>()
                .eq(WorkflowBusinessDefinition::getId, id)
                .eq(WorkflowBusinessDefinition::getVersion, version)
                .set(WorkflowBusinessDefinition::getStatus, status)
                .set(WorkflowBusinessDefinition::getVersion, version + 1));
        if (!updated) {
            throw new ServiceException("业务类型版本已变化，请刷新后重试");
        }
        return true;
    }

    /**
     * 校验流程定义编码的唯一性。
     *
     * @param entity 待校验业务类型实体
     * @throws ServiceException 任一编码重复时抛出
     */
    private void validateUnique(WorkflowBusinessDefinition entity) {
        if (baseMapper.countDuplicateBusinessType(entity.getBusinessType()) > 0) {
            throw new ServiceException("一个业务类型只能绑定一个流程定义");
        }
        if (baseMapper.countDuplicateCode(WorkflowPersistenceConstants.DEFINITION_CODE_COLUMN, entity.getDefinitionCode()) > 0) {
            throw new ServiceException("流程定义编码已存在");
        }
    }
}
