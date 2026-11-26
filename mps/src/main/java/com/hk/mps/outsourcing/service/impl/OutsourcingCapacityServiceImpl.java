package com.hk.mps.outsourcing.service.impl;

import com.hk.mps.outsourcing.convert.OutsourcingCapacityConvert;
import com.hk.mps.outsourcing.domain.OutsourcingCapacity;
import com.hk.mps.outsourcing.domain.dto.OutsourcingCapacityDTO;
import com.hk.mps.outsourcing.domain.vo.OutsourcingCapacityVO;
import com.hk.mps.outsourcing.mapper.OutsourcingCapacityMapper;
import com.hk.mps.outsourcing.service.IOutsourcingCapacityService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;
import java.util.Date;
import com.hk.basicdata.api.BasicDataFeign;
import com.hk.basicdata.api.domain.dto.SupplierQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SupplierApiVO;
import com.hk.common.security.auth.utils.SecurityUtils;

/**
 * 外协产能字段校验、厂家唯一性及权限查询业务实现。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
@Service
public class OutsourcingCapacityServiceImpl extends BaseServiceImpl<OutsourcingCapacityMapper, OutsourcingCapacity, OutsourcingCapacityVO> implements IOutsourcingCapacityService {

    @Resource
    private OutsourcingCapacityConvert outsourcingCapacityConvert;

    @Resource
    private BasicDataFeign basicDataFeign;

    /**
     * 查询当前页面允许访问的外协产能。
     *
     * @param query 查询条件
     * @return 外协产能响应列表
     */
    @Override
    public List<OutsourcingCapacityVO> selectOutsourcingCapacityList(OutsourcingCapacityDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectOutsourcingCapacityList",
                () -> getBaseMapper().selectOutsourcingCapacityList(query));
    }

    /**
     * 新增外协产能并由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertOutsourcingCapacity(OutsourcingCapacityDTO dto) {
        OutsourcingCapacity entity = outsourcingCapacityConvert.toEntity(dto);
        entity.setId(null);
        validateOutsourcingCapacity(entity, null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        return save(entity);
    }

    /**
     * 更新存在的外协产能。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOutsourcingCapacity(OutsourcingCapacityDTO dto) {
        OutsourcingCapacity original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的外协产能不存在");
        }
        OutsourcingCapacity entity = outsourcingCapacityConvert.toEntity(dto);
        validateOutsourcingCapacity(entity, original);
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        return getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 统一验证字段、状态和厂家唯一性。
     *
     * @param entity 待保存外协产能
     * @param original 原记录，新增时为空
     */
    private void validateOutsourcingCapacity(OutsourcingCapacity entity, OutsourcingCapacity original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        var violations = validator.validate(outsourcingCapacityConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        SupplierQueryApiDTO sourceQuery = new SupplierQueryApiDTO();
        sourceQuery.setIds(List.of(entity.getSupplierId()));
        List<SupplierApiVO> sources = selectSupplierSnapshots(sourceQuery);
        SupplierApiVO source = sources.stream().filter(row -> entity.getSupplierId().equals(row.getId())).findFirst().orElse(null);
        if (source == null) {
            throw new ServiceException("厂家对应的供应商不存在");
        }
        entity.setSupplierCode(source.getSupplierCode());
        entity.setSupplierName(source.getSupplierName());
        entity.setSupplierOrgId(source.getOrgId());
        entity.setSupplierOrgCode(source.getOrgCode());
        entity.setSupplierOrgName(source.getOrgName());
        if (entity.getUnit() != null && entity.getUnit().isBlank()) {
            entity.setUnit(null);
        }
        OutsourcingCapacityVO existing = getBaseMapper().selectBySupplierId(entity.getSupplierId());
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("该厂家已有外协产能，请修改现有记录");
        }
    }

    /**
     * 查询明确指定的厂家来源，远程失败时禁止保存无效快照。
     *
     * @param query 厂家标识或编码集合
     * @return 来源快照集合
     */
    @Override
    public List<SupplierApiVO> selectSupplierSnapshots(SupplierQueryApiDTO query) {
        if (query == null || !query.isSelectionProvided()) {
            return List.of();
        }
        var response = basicDataFeign.selectSupplierSnapshots(query);
        if (response == null || response.getCode() != 200 || response.getData() == null) {
            throw new ServiceException("获取供应商失败，请稍后重试");
        }
        return response.getData();
    }
}
