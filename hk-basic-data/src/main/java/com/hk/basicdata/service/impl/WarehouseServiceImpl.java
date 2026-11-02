package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.OrganizationConvert;
import com.hk.basicdata.convert.WarehouseConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.dto.WarehouseDTO;
import com.hk.basicdata.domain.vo.OrganizationVO;
import com.hk.basicdata.domain.vo.WarehouseVO;
import com.hk.basicdata.mapper.OrganizationMapper;
import com.hk.basicdata.mapper.WarehouseMapper;
import com.hk.basicdata.service.IWarehouseService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 仓库信息服务实现。
 *
 * @author hk
 * @date 2026-08-18 16:36:00
 */
@Service
public class WarehouseServiceImpl extends BaseServiceImpl<WarehouseMapper, Warehouse, WarehouseVO>
        implements IWarehouseService {

    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private WarehouseConvert warehouseConvert;

    @Resource
    private OrganizationMapper organizationMapper;

    @Resource
    private OrganizationConvert organizationConvert;

    /**
     * 根据条件及当前页面数据权限查询仓库列表。
     *
     * @param query 查询条件
     * @return 仓库信息列表
     */
    @Override
    public List<WarehouseVO> selectWarehouseList(WarehouseDTO query) {
        List<WarehouseVO> rows = queryWithDataPermission(WarehouseMapper.class, "selectWarehouseList",
                () -> warehouseMapper.selectWarehouseList(query));
        return invoke(rows, true);
    }

    /**
     * 批量组装所属组织，根据参数决定关联查询是否执行当前页面的数据权限过滤。
     * 无权限或不存在的关联对象返回空，保留原集合、顺序及分页信息。
     *
     * @param rows 已经过主查询权限过滤的列表数据
     * @param dataPermission 是否对关联查询启用数据权限过滤
     * @return 完成关联组装的原集合
     */
    @Override
    protected List<WarehouseVO> invoke(List<WarehouseVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (WarehouseVO row : rows) {
            if (row.getOrgId() != null && row.getOrgId() > 0L) {
                ids.add(row.getOrgId());
            }
        }
        List<Long> relatedIds = new ArrayList<>(ids);
        Map<Long, OrganizationVO> relatedById = new HashMap<>();
        for (int offset = 0; offset < relatedIds.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<Long> batch = relatedIds.subList(offset,
                    Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, relatedIds.size()));
            List<Organization> related;
            if (dataPermission) {
                related = queryWithDataPermission(OrganizationMapper.class, "selectList",
                        () -> organizationMapper.selectList(Wrappers.<Organization>lambdaQuery().in(Organization::getId, batch)));
            } else {
                related = organizationMapper.selectList(Wrappers.<Organization>lambdaQuery().in(Organization::getId, batch));
            }
            for (Organization record : related) {
                relatedById.put(record.getId(), organizationConvert.toVo(record));
            }
        }
        for (WarehouseVO row : rows) {
            row.setOrganization(relatedById.get(row.getOrgId()));
        }
        return rows;
    }

    /**
     * 校验仓库代码是否唯一。
     *
     * @param dto 仓库信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkWarehouseCodeUnique(WarehouseDTO dto) {
        Warehouse warehouse = warehouseConvert.toEntity(dto);
        Long warehouseId = StringUtils.isNull(warehouse.getId()) ? -1L : warehouse.getId();
        WarehouseVO source = warehouseMapper.selectByWarehouseCode(warehouse.getWarehouseCode());
        Warehouse existingWarehouse = source == null ? null : warehouseConvert.toEntityFromVo(source);
        return StringUtils.isNull(existingWarehouse)
                || existingWarehouse.getId().longValue() == warehouseId.longValue();
    }

    /**
     * 校验并补全所属组织信息。
     *
     * @param warehouse 仓库信息
     */
    @Override
    public void normalizeOrganization(Warehouse warehouse) {
        Organization organization = organizationMapper.selectById(warehouse.getOrgId());
        if (StringUtils.isNull(organization)) {
            throw new ServiceException("所选组织不存在");
        }
        warehouse.setOrgCode(organization.getOrgCode());
        warehouse.setOrgName(organization.getOrgName());
    }

    /**
     * 批量删除仓库信息。
     *
     * @param ids 仓库标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteWarehouseByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
