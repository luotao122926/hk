package com.hk.mps.process.service.impl;

import com.hk.mps.process.convert.ProcessSegmentConvert;
import com.hk.mps.process.domain.ProcessSegment;
import com.hk.mps.process.domain.dto.ProcessSegmentDTO;
import com.hk.mps.process.domain.vo.ProcessSegmentVO;
import com.hk.mps.process.mapper.ProcessSegmentMapper;
import com.hk.mps.process.service.IProcessSegmentService;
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
 * 工艺段字段校验、编码唯一性及权限查询业务实现。
 *
 * @author hk
 * @date 2026-11-25 17:18:00
 */
@Service
public class ProcessSegmentServiceImpl extends BaseServiceImpl<ProcessSegmentMapper, ProcessSegment, ProcessSegmentVO> implements IProcessSegmentService {

    @Resource
    private ProcessSegmentConvert processSegmentConvert;

    @Resource
    private BasicDataFeign basicDataFeign;

    /**
     * 查询当前页面允许访问的工艺段。
     *
     * @param query 查询条件
     * @return 工艺段响应列表
     */
    @Override
    public List<ProcessSegmentVO> selectProcessSegmentList(ProcessSegmentDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectProcessSegmentList",
                () -> getBaseMapper().selectProcessSegmentList(query));
    }

    /**
     * 新增工艺段并由公共持久化逻辑生成默认主键。
     *
     * @param dto 新增数据
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertProcessSegment(ProcessSegmentDTO dto) {
        ProcessSegment entity = processSegmentConvert.toEntity(dto);
        entity.setId(null);
        validateProcessSegment(entity, null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        return save(entity);
    }

    /**
     * 更新存在的工艺段。
     *
     * @param dto 修改数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProcessSegment(ProcessSegmentDTO dto) {
        ProcessSegment original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的工艺段不存在");
        }
        ProcessSegment entity = processSegmentConvert.toEntity(dto);
        validateProcessSegment(entity, original);
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        return getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 统一验证字段、状态和编码唯一性。
     *
     * @param entity 待保存工艺段
     * @param original 原记录，新增时为空
     */
    private void validateProcessSegment(ProcessSegment entity, ProcessSegment original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        var violations = validator.validate(processSegmentConvert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        List<OrganizationApiVO> organizations = selectOrganizationSnapshots(List.of(entity.getOrgCode()));
        if (organizations.size() != 1) {
            throw new ServiceException("组织编码对应的生产组织不存在");
        }
        if (organizations.get(0).getId() == null) {
            throw new ServiceException("生产组织快照缺少标识，请更新基础数据服务");
        }
        entity.setOrgId(organizations.get(0).getId());
        entity.setOrgCode(organizations.get(0).getOrgCode());
        entity.setOrgName(organizations.get(0).getOrgName());
        ProcessSegmentVO existing = getBaseMapper().selectByProcessSegmentCode(entity.getProcessSegmentCode());
        if (existing != null && (original == null || !Objects.equals(existing.getId(), original.getId()))) {
            throw new ServiceException("工艺段编码已存在");
        }
    }

    /**
     * 每批最多查询500个组织，远程失败时终止保存，避免写入未经校验的快照。
     *
     * @param orgCodes 组织编码集合
     * @return 生产组织快照集合
     */
    @Override
    public List<OrganizationApiVO> selectOrganizationSnapshots(List<String> orgCodes) {
        if (orgCodes == null || orgCodes.isEmpty()) {
            return List.of();
        }
        List<String> codes = orgCodes.stream().filter(Objects::nonNull)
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
