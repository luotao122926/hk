package com.hk.mps.outsourcing.service.impl;

import com.hk.mps.outsourcing.convert.OutsourcingQuotaConvert;
import com.hk.mps.outsourcing.domain.OutsourcingQuota;
import com.hk.mps.outsourcing.domain.dto.OutsourcingQuotaDTO;
import com.hk.mps.outsourcing.domain.vo.OutsourcingQuotaVO;
import com.hk.mps.outsourcing.mapper.OutsourcingQuotaMapper;
import com.hk.mps.outsourcing.service.IOutsourcingQuotaService;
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
import com.hk.basicdata.api.domain.dto.OrganizationQueryApiDTO;
import com.hk.basicdata.api.domain.vo.OrganizationApiVO;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.security.auth.utils.SecurityUtils;

/**
 * 外协限额字段校验、编码唯一性及权限查询业务实现。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
@Service
public class OutsourcingQuotaServiceImpl extends BaseServiceImpl<OutsourcingQuotaMapper, OutsourcingQuota, OutsourcingQuotaVO> implements IOutsourcingQuotaService {

    @Resource
    private OutsourcingQuotaConvert outsourcingQuotaConvert;

    @Resource
    private BasicDataFeign basicDataFeign;

    /**
     * 查询当前页面允许访问的外协限额。
     *
     * @param query 查询条件
     * @return 外协限额响应列表
     */
    @Override
    public List<OutsourcingQuotaVO> selectOutsourcingQuotaList(OutsourcingQuotaDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectOutsourcingQuotaList",
                () -> getBaseMapper().selectOutsourcingQuotaList(query));
    }

    /**
     * 新增外协限额并由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertOutsourcingQuota(OutsourcingQuotaDTO dto) {
        OutsourcingQuota entity = outsourcingQuotaConvert.toEntity(dto);
        entity.setId(null);
        validateOutsourcingQuota(entity, null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        return save(entity);
    }

    /**
     * 更新存在的外协限额。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOutsourcingQuota(OutsourcingQuotaDTO dto) {
        OutsourcingQuota original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的外协限额不存在");
        }
        OutsourcingQuota entity = outsourcingQuotaConvert.toEntity(dto);
        validateOutsourcingQuota(entity, original);
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        return getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 统一验证字段、状态和编码唯一性。
     *
     * @param entity 待保存外协限额
     * @param original 原记录，新增时为空
     */
    private void validateOutsourcingQuota(OutsourcingQuota entity, OutsourcingQuota original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        var violations = validator.validate(outsourcingQuotaConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        List<OrganizationApiVO> companies = selectCompanySnapshots(List.of(entity.getCompanyCode()));
        if (companies.size() != 1) {
            throw new ServiceException("公司编码对应的生产组织不存在");
        }
        entity.setCompanyCode(companies.get(0).getOrgCode());
        entity.setCompanyName(companies.get(0).getOrgName());
        OutsourcingQuotaVO existing = getBaseMapper().selectByCompanyCode(entity.getCompanyCode());
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("该公司的外协限额已存在");
        }
    }

    /**
     * 每批最多查询500个公司，远程失败时终止保存，避免写入未经校验的快照。
     *
     * @param companyCodes 公司编码集合
     * @return 生产组织快照集合
     */
    @Override
    public List<OrganizationApiVO> selectCompanySnapshots(List<String> companyCodes) {
        if (companyCodes == null || companyCodes.isEmpty()) {
            return List.of();
        }
        List<String> codes = companyCodes.stream().filter(Objects::nonNull)
                .filter(code -> !code.isBlank()).distinct().toList();
        return BatchQueryUtils.query(codes, batch -> {
            OrganizationQueryApiDTO query = new OrganizationQueryApiDTO();
            query.setOrgCodes(batch);
            var response = basicDataFeign.selectCompanySnapshots(query);
            if (response == null || response.getCode() != 200 || response.getData() == null) {
                throw new ServiceException("获取生产组织失败，请稍后重试");
            }
            return response.getData();
        });
    }
}
