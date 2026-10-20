package com.hk.basicdata.service.impl;

import com.hk.basicdata.convert.WarehouseConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.dto.WarehouseDTO;
import com.hk.basicdata.domain.vo.WarehouseVO;
import com.hk.basicdata.mapper.OrganizationMapper;
import com.hk.basicdata.mapper.WarehouseMapper;
import com.hk.basicdata.service.IWarehouseService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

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

    /**
     * 根据条件及当前页面数据权限查询仓库列表。
     *
     * @param query 查询条件
     * @return 仓库信息列表
     */
    @Override
    public List<WarehouseVO> selectWarehouseList(WarehouseDTO query) {
        return queryWithDataPermission(WarehouseMapper.class, "selectWarehouseList",
                () -> warehouseMapper.selectWarehouseList(query));
    }

    /**
     * 校验仓库代码是否唯一。
     *
     * @param warehouse 仓库信息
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
    public int deleteWarehouseByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
