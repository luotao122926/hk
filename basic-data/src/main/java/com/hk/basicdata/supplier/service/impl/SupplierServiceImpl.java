package com.hk.basicdata.supplier.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.basicdata.supplier.convert.SupplierConvert;
import com.hk.basicdata.supplier.domain.Supplier;
import com.hk.basicdata.supplier.domain.dto.SupplierDTO;
import com.hk.basicdata.supplier.domain.vo.SupplierVO;
import com.hk.basicdata.supplier.mapper.SupplierMapper;
import com.hk.basicdata.supplier.service.ISupplierService;
import jakarta.annotation.Resource;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.organization.domain.Organization;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import com.hk.basicdata.api.domain.dto.SupplierQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SupplierApiVO;

/**
 * 供应商业务实现。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
@Service
public class SupplierServiceImpl extends BaseServiceImpl<SupplierMapper, Supplier, SupplierVO>
        implements ISupplierService {

    @Resource
    private SupplierConvert supplierConvert;

    @Resource
    private OrganizationMapper organizationMapper;

    /**
     * 查询受当前页面数据权限管控的主数据。
     *
     * @param query 查询条件
     * @return 供应商列表
     */
    @Override
    public List<SupplierVO> selectSupplierList(SupplierDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectSupplierList",
                () -> getBaseMapper().selectSupplierList(query));
    }

    /**
     * 校验并新增供应商。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertSupplier(SupplierDTO dto) {
        Supplier entity = supplierConvert.toEntity(dto);
        entity.setId(null);
        validateAndFill(entity, null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        entity.setUpdateBy(null);
        entity.setUpdateTime(null);
        return save(entity);
    }

    /**
     * 校验并更新供应商。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSupplier(SupplierDTO dto) {
        Supplier original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的供应商不存在");
        }
        Supplier entity = supplierConvert.toEntity(dto);
        validateAndFill(entity, original);
        entity.setCreateBy(original.getCreateBy());
        entity.setCreateTime(original.getCreateTime());
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        return getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 统一校验关联、填充数据并检查字段和唯一性约束。
     *
     * @param entity   待新增或更新的数据
     * @param original 原记录，新增时为空
     */
    private void validateAndFill(Supplier entity, Supplier original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original != null ? original.getStatus() : CommonStatus.ENABLED.getCode());
        }
        var violations = validator.validate(supplierConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if (entity.getOrgCode() == null || entity.getOrgCode().isBlank()) {
            entity.setOrgId(null);
            entity.setOrgCode(null);
            entity.setOrgName(null);
        } else {
            Organization related = organizationMapper.selectOne(Wrappers.<Organization>lambdaQuery()
                    .eq(Organization::getOrgCode, entity.getOrgCode()));
            if (related == null) {
                throw new ServiceException("所属组织编码不存在");
            }
            entity.setOrgId(related.getId());
            entity.setOrgCode(related.getOrgCode());
            entity.setOrgName(related.getOrgName());
        }
        SupplierVO duplicate = getBaseMapper().selectBySupplierCodeAndOrgCode(supplierConvert.toDto(entity));
        if (duplicate != null && !Objects.equals(duplicate.getId(), entity.getId())) {
            throw new ServiceException("同一组织下供应商编码已存在");
        }
    }

    /**
     * 在当前租户内批量查询指定厂家，编码重码时返回各组织的来源记录。
     *
     * @param query 厂家标识或编码集合
     * @return 来源快照集合
     */
    @Override
    public List<SupplierApiVO> selectSupplierSnapshots(SupplierQueryApiDTO query) {
        if (query == null || !query.isSelectionProvided()) {
            return List.of();
        }
        boolean hasIds = query.getIds() != null && !query.getIds().isEmpty();
        boolean hasCodes = query.getSupplierCodes() != null && !query.getSupplierCodes().isEmpty();
        return list(Wrappers.<Supplier>lambdaQuery().and(wrapper -> {
            if (hasIds) {
                wrapper.in(Supplier::getId, query.getIds());
            }
            if (hasCodes) {
                if (hasIds) {
                    wrapper.or();
                }
                wrapper.in(Supplier::getSupplierCode, query.getSupplierCodes());
            }
        })).stream().map(supplierConvert::toApiVo).toList();
    }
}
