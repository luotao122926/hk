package com.hk.mps.routing.service.impl;

import com.hk.basicdata.api.BasicDataFeign;
import com.hk.basicdata.api.domain.dto.ItemSnapshotQueryApiDTO;
import com.hk.basicdata.api.domain.vo.ItemSnapshotApiVO;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.mps.process.domain.vo.ProcessSegmentVO;
import com.hk.mps.process.mapper.ProcessSegmentMapper;
import com.hk.mps.routing.convert.ItemRoutingStageConvert;
import com.hk.mps.routing.domain.ItemRoutingStage;
import com.hk.mps.routing.domain.dto.ItemRoutingStageDTO;
import com.hk.mps.routing.domain.vo.ItemRoutingStageVO;
import com.hk.mps.routing.mapper.ItemRoutingStageMapper;
import com.hk.mps.routing.service.IItemRoutingStageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 物料工艺路线关联校验、组合唯一性与周期持久化。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
@Service
public class ItemRoutingStageServiceImpl extends BaseServiceImpl<ItemRoutingStageMapper, ItemRoutingStage, ItemRoutingStageVO> implements IItemRoutingStageService {

    @Resource
    private ItemRoutingStageConvert convert;

    @Resource
    private BasicDataFeign basicDataFeign;

    @Resource
    private ProcessSegmentMapper processSegmentMapper;

    /**
     * 按页面数据权限查询路线明细。
     *
     * @param query 查询条件
     * @return 路线工艺段明细
     */
    @Override
    public List<ItemRoutingStageVO> selectItemRoutingStageList(ItemRoutingStageDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectItemRoutingStageList",
                () -> baseMapper.selectItemRoutingStageList(query));
    }

    /**
     * 校验并新增路线明细，主键由公共雪花算法生成。
     *
     * @param dto 新增数据
     * @return 是否保存成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertItemRoutingStage(ItemRoutingStageDTO dto) {
        ItemRoutingStage entity = convert.toEntity(dto);
        entity.setId(null);
        validateRouting(entity, null);
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        return save(entity);
    }

    /**
     * 修改存在的路线工艺段周期。
     *
     * @param dto 修改数据
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateItemRoutingStage(ItemRoutingStageDTO dto) {
        ItemRoutingStage original = dto.getId() == null ? null : getById(dto.getId());
        if (original == null) {
            throw new ServiceException("待修改的物料工艺路线不存在");
        }
        ItemRoutingStage entity = convert.toEntity(dto);
        validateRouting(entity, original);
        entity.setUpdateBy(SecurityUtils.getUsername());
        entity.setUpdateTime(new Date());
        return baseMapper.batchUpdate(List.of(entity)) > 0;
    }

    /**
     * 校验必填、精度、来源及组合业务键，并以来源数据覆盖快照。
     *
     * @param entity 待保存实体
     * @param original 原记录，新增时为空
     */
    private void validateRouting(ItemRoutingStage entity, ItemRoutingStage original) {
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? CommonStatus.ENABLED.getCode() : original.getStatus());
        }
        var violations = validator.validate(convert.toDto(entity));
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        List<ItemSnapshotApiVO> items = selectItemSnapshots(List.of(entity.getItemCode()));
        if (items.size() != 1 || items.get(0).getId() == null) {
            throw new ServiceException("物料编码对应的物料不存在");
        }
        ItemSnapshotApiVO item = items.get(0);
        entity.setItemId(item.getId());
        entity.setItemCode(item.getItemCode());
        entity.setItemName(item.getItemName());
        ProcessSegmentVO segment = processSegmentMapper.selectByProcessSegmentCode(entity.getProcessSegmentCode());
        if (segment == null) {
            throw new ServiceException("工艺段编码对应的工艺段不存在");
        }
        entity.setProcessSegmentId(segment.getId());
        entity.setProcessSegmentCode(segment.getProcessSegmentCode());
        entity.setProcessSegmentName(segment.getProcessSegmentName());
        ItemRoutingStageVO duplicate = baseMapper.selectByBusinessKey(convert.toDto(entity));
        if (duplicate != null && (original == null || !Objects.equals(original.getId(), duplicate.getId()))) {
            throw new ServiceException("同一物料、工艺路线版本和工艺段的记录已存在");
        }
    }

    /**
     * 分批查询明确指定的物料，不将空编码集合扩展为全量查询。
     *
     * @param itemCodes 物料编码集合
     * @return 物料来源快照
     */
    @Override
    public List<ItemSnapshotApiVO> selectItemSnapshots(List<String> itemCodes) {
        if (itemCodes == null || itemCodes.isEmpty()) {
            return List.of();
        }
        List<String> codes = itemCodes.stream().filter(Objects::nonNull).filter(code -> !code.isBlank()).distinct().toList();
        return BatchQueryUtils.query(codes, batch -> {
            ItemSnapshotQueryApiDTO query = new ItemSnapshotQueryApiDTO();
            query.setItemCodes(batch);
            var response = basicDataFeign.selectItemSnapshots(query);
            if (response == null || response.getCode() != 200 || response.getData() == null) {
                throw new ServiceException("获取物料失败，请稍后重试");
            }
            return response.getData();
        });
    }
}