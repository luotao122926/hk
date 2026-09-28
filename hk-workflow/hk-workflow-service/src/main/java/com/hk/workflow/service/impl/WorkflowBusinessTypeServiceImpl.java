package com.hk.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.workflow.convert.WorkflowBusinessTypeConvert;
import com.hk.workflow.domain.WorkflowBusinessType;
import com.hk.workflow.domain.dto.WorkflowBusinessTypeDTO;
import com.hk.workflow.domain.vo.WorkflowBusinessTypeVO;
import com.hk.workflow.mapper.WorkflowBusinessTypeMapper;
import com.hk.workflow.service.IWorkflowBusinessTypeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * 工作流业务类型服务实现。
 *
 * @author hk
 * @date 2026-09-28 11:06:37
 */
@Service
public class WorkflowBusinessTypeServiceImpl
        extends BatchServiceImpl<WorkflowBusinessTypeMapper, WorkflowBusinessType>
        implements IWorkflowBusinessTypeService {

    private final WorkflowBusinessTypeConvert businessTypeConvert;

    /**
     * 创建工作流业务类型服务。
     *
     * @param businessTypeConvert 业务类型模型转换器
     */
    public WorkflowBusinessTypeServiceImpl(WorkflowBusinessTypeConvert businessTypeConvert) {
        this.businessTypeConvert = businessTypeConvert;
    }

    /**
     * 按条件查询业务类型。
     *
     * @param query 查询条件
     * @return 业务类型列表
     */
    @Override
    public List<WorkflowBusinessTypeVO> selectList(WorkflowBusinessTypeDTO query) {
        normalizeQuery(query);
        return baseMapper.selectWorkflowBusinessTypeList(query);
    }

    /**
     * 查询业务类型详情。
     *
     * @param id 记录标识
     * @return 业务类型详情
     */
    @Override
    public WorkflowBusinessTypeVO selectDetail(Long id) {
        return baseMapper.selectWorkflowBusinessTypeById(id);
    }

    /**
     * 按稳定业务类型编码查询业务类型。
     *
     * @param businessType 业务类型编码
     * @return 业务类型，不存在时返回空
     */
    @Override
    public WorkflowBusinessTypeVO selectByBusinessType(String businessType) {
        return baseMapper.selectByBusinessType(normalizeUpper(businessType));
    }

    /**
     * 新增业务类型。
     *
     * @param dto 业务类型请求
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createBusinessType(WorkflowBusinessTypeDTO dto) {
        WorkflowBusinessType entity = businessTypeConvert.toEntity(dto);
        normalizeCodes(entity);
        validateUnique(entity);
        entity.setCurrentFormVersionId(null);
        entity.setCurrentProcessVersionId(null);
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
    public boolean updateBusinessType(WorkflowBusinessTypeDTO dto) {
        WorkflowBusinessType entity = businessTypeConvert.toEntity(dto);
        WorkflowBusinessType existing = requireExisting(dto.getId());
        entity.setBusinessType(existing.getBusinessType());
        entity.setFormCode(existing.getFormCode());
        entity.setProcessCode(existing.getProcessCode());
        entity.setCurrentFormVersionId(existing.getCurrentFormVersionId());
        entity.setCurrentProcessVersionId(existing.getCurrentProcessVersionId());
        entity.setStatus(existing.getStatus());
        entity.setUpdateBy(SecurityUtils.getUsername());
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
        boolean updated = update(new LambdaUpdateWrapper<WorkflowBusinessType>()
                .eq(WorkflowBusinessType::getId, id)
                .eq(WorkflowBusinessType::getVersion, version)
                .set(WorkflowBusinessType::getStatus, status)
                .set(WorkflowBusinessType::getVersion, version + 1));
        if (!updated) {
            throw new ServiceException("业务类型版本已变化，请刷新后重试");
        }
        return true;
    }

    /**
     * 使用乐观锁切换当前发布的表单和流程版本。
     *
     * @param id 业务类型记录标识
     * @param formVersionId 表单版本标识
     * @param processVersionId 流程版本标识
     * @param version 期望版本
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCurrentVersions(Long id, Long formVersionId, Long processVersionId, Integer version) {
        if (id == null || formVersionId == null || processVersionId == null || version == null) {
            throw new ServiceException("业务类型和发布版本标识不能为空");
        }
        boolean updated = update(new LambdaUpdateWrapper<WorkflowBusinessType>()
                .eq(WorkflowBusinessType::getId, id)
                .eq(WorkflowBusinessType::getVersion, version)
                .set(WorkflowBusinessType::getCurrentFormVersionId, formVersionId)
                .set(WorkflowBusinessType::getCurrentProcessVersionId, processVersionId)
                .set(WorkflowBusinessType::getVersion, version + 1));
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
    private WorkflowBusinessType requireExisting(Long id) {
        WorkflowBusinessType existing = id == null ? null : getById(id);
        if (existing == null) {
            throw new ServiceException("工作流业务类型不存在");
        }
        return existing;
    }

    /**
     * 校验业务类型、表单和流程编码的唯一性。
     *
     * @param entity 待校验业务类型实体
     * @throws ServiceException 任一编码重复时抛出
     */
    private void validateUnique(WorkflowBusinessType entity) {
        checkUnique("business_type", entity.getBusinessType(), entity.getId(), "业务类型编码");
        checkUnique("form_code", entity.getFormCode(), entity.getId(), "表单编码");
        checkUnique("process_code", entity.getProcessCode(), entity.getId(), "流程编码");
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
    private static void normalizeCodes(WorkflowBusinessType entity) {
        entity.setBusinessType(normalizeUpper(entity.getBusinessType()));
        entity.setFormCode(normalizeLower(entity.getFormCode()));
        entity.setProcessCode(normalizeLower(entity.getProcessCode()));
        entity.setExtensionService(normalizeLower(entity.getExtensionService()));
    }

    /**
     * 规范化业务类型查询条件。
     *
     * @param query 查询条件
     */
    private static void normalizeQuery(WorkflowBusinessTypeDTO query) {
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
