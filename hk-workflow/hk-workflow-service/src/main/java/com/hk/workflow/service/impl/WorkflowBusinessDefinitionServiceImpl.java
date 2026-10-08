package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.workflow.convert.WorkflowBusinessDefinitionConvert;
import com.hk.workflow.domain.WorkflowBusinessDefinition;
import com.hk.workflow.domain.dto.WorkflowBusinessDefinitionDTO;
import com.hk.workflow.domain.enums.WorkflowBusinessTypeEnum;
import com.hk.workflow.domain.enums.WorkflowExtensionService;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;
import com.hk.workflow.mapper.WorkflowBusinessDefinitionMapper;
import com.hk.workflow.service.IWorkflowBusinessDefinitionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * 工作流业务定义服务实现。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Service
public class WorkflowBusinessDefinitionServiceImpl
        extends BatchServiceImpl<WorkflowBusinessDefinitionMapper, WorkflowBusinessDefinition>
        implements IWorkflowBusinessDefinitionService {

    private final WorkflowBusinessDefinitionConvert businessDefinitionConvert;

    /**
     * 创建工作流业务类型服务。
     *
     * @param businessDefinitionConvert 业务定义模型转换器
     */
    public WorkflowBusinessDefinitionServiceImpl(WorkflowBusinessDefinitionConvert businessDefinitionConvert) {
        this.businessDefinitionConvert = businessDefinitionConvert;
    }

    /**
     * 按条件查询业务类型。
     *
     * @param query 查询条件
     * @return 业务类型列表
     */
    @Override
    public List<WorkflowBusinessDefinitionVO> selectList(WorkflowBusinessDefinitionDTO query) {
        normalizeQuery(query);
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
     * 新增业务类型。
     *
     * @param dto 业务类型请求
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createBusinessDefinition(WorkflowBusinessDefinitionDTO dto) {
        WorkflowBusinessDefinition entity = businessDefinitionConvert.toEntity(dto);
        normalizeCodes(entity);
        entity.setIcon(dto.getIcon() == null ? "" : dto.getIcon().trim());
        validateBusinessType(entity.getBusinessType());
        validateExtensionService(entity.getExtensionService());
        validateUnique(entity);
        entity.setVersion(0);
        if (entity.getStatus() == null) {
            entity.setStatus("0");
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
        WorkflowBusinessDefinition existing = requireExisting(dto.getId());
        entity.setBusinessType(existing.getBusinessType());
        entity.setDefinitionCode(existing.getDefinitionCode());
        entity.setIcon(dto.getIcon() == null ? existing.getIcon() : dto.getIcon().trim());
        entity.setStatus(existing.getStatus());
        entity.setExtensionService(normalizeLower(entity.getExtensionService()));
        entity.setUpdateBy(SecurityUtils.getUsername());
        validateBusinessType(entity.getBusinessType());
        validateExtensionService(entity.getExtensionService());
        validateUnique(entity);
        if (!updateById(entity)) {
            throw new ServiceException("业务类型版本已变化，请刷新后重试");
        }
        return true;
    }

    /**
     * 修改业务类型状态。
     *
     * @param id 记录标识
     * @param status 状态
     * @param version 期望版本
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long id, String status, Integer version) {
        if (!"0".equals(status) && !"1".equals(status)) {
            throw new ServiceException("业务类型状态只能为0或1");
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
     * 获取必须存在的业务类型记录。
     *
     * @param id 业务类型记录标识
     * @return 业务类型实体
     * @throws ServiceException 记录不存在时抛出
     */
    private WorkflowBusinessDefinition requireExisting(Long id) {
        WorkflowBusinessDefinition existing = id == null ? null : getById(id);
        if (existing == null) {
            throw new ServiceException("工作流业务类型不存在");
        }
        return existing;
    }

    /**
     * 校验流程定义编码的唯一性。
     *
     * @param entity 待校验业务类型实体
     * @throws ServiceException 任一编码重复时抛出
     */
    private void validateUnique(WorkflowBusinessDefinition entity) {
        checkUnique("definition_code", entity.getDefinitionCode(), entity.getId(), "流程定义编码");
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
     * 校验指定编码字段是否唯一。
     *
     * @param field 数据库字段名
     * @param value 编码值
     * @param id 当前记录标识，新增时为空
     * @param label 字段中文名称
     * @throws ServiceException 编码重复时抛出
     */
    private void checkUnique(String field, String value, Long id, String label) {
        if (baseMapper.countDuplicateCode(field, value, id) > 0) {
            throw new ServiceException(label + "已存在");
        }
    }

    /**
     * 规范化业务类型的稳定编码。
     *
     * @param entity 业务类型实体
     */
    private static void normalizeCodes(WorkflowBusinessDefinition entity) {
        entity.setBusinessType(normalizeUpper(entity.getBusinessType()));
        entity.setDefinitionCode(normalizeLower(entity.getDefinitionCode()));
        entity.setExtensionService(normalizeLower(entity.getExtensionService()));
    }

    /**
     * 规范化业务类型查询条件。
     *
     * @param query 查询条件
     */
    private static void normalizeQuery(WorkflowBusinessDefinitionDTO query) {
        if (query != null && query.getBusinessType() != null && !query.getBusinessType().isBlank()) {
            query.setBusinessType(normalizeUpper(query.getBusinessType()));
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
}
