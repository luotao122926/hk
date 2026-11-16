package com.hk.basicdata.planning.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.planning.convert.TransferPathConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.TransferPath;
import com.hk.basicdata.planning.domain.dto.TransferPathDTO;
import com.hk.basicdata.planning.domain.vo.TransferPathVO;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.planning.mapper.PlanLocationMapper;
import com.hk.basicdata.planning.mapper.TransferPathMapper;
import com.hk.basicdata.planning.service.ITransferPathService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 转运路径业务实现，关联填充完成后统一执行字段校验。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
@Service
public class TransferPathServiceImpl extends BaseServiceImpl<TransferPathMapper, TransferPath, TransferPathVO>
        implements ITransferPathService {

    @Resource
    private TransferPathConvert converter;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private PlanLocationMapper locationMapper;

    /**
     * 查询应用当前页面数据权限的主数据。
     *
     * @param query 查询条件
     * @return 转运路径列表
     */
    @Override
    public List<TransferPathVO> selectTransferPathList(TransferPathDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectTransferPathList",
                () -> getBaseMapper().selectTransferPathList(query));
    }

    /**
     * 校验关联和字段后新增转运路径。
     *
     * @param dto 转运路径
     * @return 是否新增成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertTransferPath(TransferPathDTO dto) {
        TransferPath entity = converter.toEntity(dto);
        entity.setId(null);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(CommonStatus.ENABLED.getCode());
        }
        validateAndFill(entity);
        return save(entity);
    }

    /**
     * 校验关联和字段后更新，支持清空可选成本、批量和日期。
     *
     * @param dto 转运路径
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTransferPath(TransferPathDTO dto) {
        TransferPath original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的转运路径不存在");
        }
        TransferPath entity = converter.toEntity(dto);
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original.getStatus());
        }
        validateAndFill(entity);
        return getBaseMapper().batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 一次查询双地点，校验物料关联并填充真实快照，随后执行字段约束。
     *
     * @param entity 转运路径
     * @throws ServiceException 关联不存在、地点相同或字段不合法时抛出
     */
    private void validateAndFill(TransferPath entity) {
        List<PlanLocation> locations = locationMapper.selectList(Wrappers.<PlanLocation>lambdaQuery()
                .in(PlanLocation::getPlanLocationCode,
                        Arrays.asList(entity.getFromPlanLocation(), entity.getToPlanLocation())));
        String fromCode = entity.getFromPlanLocation() == null ? "" : entity.getFromPlanLocation().stripTrailing();
        String toCode = entity.getToPlanLocation() == null ? "" : entity.getToPlanLocation().stripTrailing();
        PlanLocation from = locations.stream().filter(location -> location.getPlanLocationCode().equalsIgnoreCase(fromCode))
                .findFirst().orElse(null);
        PlanLocation to = locations.stream().filter(location -> location.getPlanLocationCode().equalsIgnoreCase(toCode))
                .findFirst().orElse(null);
        if (from == null) {
            throw new ServiceException("来源计划地点不存在");
        }
        if (to == null) {
            throw new ServiceException("终点计划地点不存在");
        }
        if (Objects.equals(from.getId(), to.getId())) {
            throw new ServiceException("来源计划地点与终点计划地点不能相同");
        }
        entity.setFromPlanLocationId(from.getId());
        entity.setFromPlanLocation(from.getPlanLocationCode());
        entity.setFromPlanLocationName(from.getLocationName());
        entity.setToPlanLocationId(to.getId());
        entity.setToPlanLocation(to.getPlanLocationCode());
        entity.setToPlanLocationName(to.getLocationName());
        Item item = itemMapper.selectOne(Wrappers.<Item>lambdaQuery().eq(Item::getItemCode, entity.getItemCode()));
        if (item == null) {
            throw new ServiceException("物料编码不存在");
        }
        entity.setItemId(item.getId());
        entity.setItemCode(item.getItemCode());
        entity.setItemName(item.getItemName());
        var violations = validator.validate(converter.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
    }
}
