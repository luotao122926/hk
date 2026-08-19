package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.mapper.OrganizationMapper;
import com.hk.basicdata.mapper.WarehouseMapper;
import com.hk.basicdata.service.IWarehouseService;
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
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse>
        implements IWarehouseService {

    /**
     * 仓库信息数据访问接口。
     */
    @Resource
    private WarehouseMapper warehouseMapper;

    /**
     * 组织信息数据访问接口。
     */
    @Resource
    private OrganizationMapper organizationMapper;

    /**
     * 根据条件查询仓库列表。
     *
     * @param warehouse 查询条件
     * @return 仓库信息列表
     */
    @Override
    public List<Warehouse> selectWarehouseList(Warehouse warehouse) {
        return warehouseMapper.selectWarehouseList(warehouse);
    }

    /**
     * 校验仓库代码是否唯一。
     *
     * @param warehouse 仓库信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkWarehouseCodeUnique(Warehouse warehouse) {
        Long warehouseId = StringUtils.isNull(warehouse.getId()) ? -1L : warehouse.getId();
        Warehouse existingWarehouse = warehouseMapper.selectByWarehouseCode(warehouse.getWarehouseCode());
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
