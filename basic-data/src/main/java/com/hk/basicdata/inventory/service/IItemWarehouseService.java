package com.hk.basicdata.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.inventory.domain.ItemWarehouse;
import com.hk.basicdata.inventory.domain.dto.ItemWarehouseDTO;
import com.hk.basicdata.inventory.domain.vo.ItemWarehouseVO;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.web.domain.LabelValue;

import java.util.List;
import java.util.Map;

/**
 * 物料仓库关系业务接口。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
public interface IItemWarehouseService extends IService<ItemWarehouse> {

    /**
     * 根据条件与当前页面权限查询关系列表。
     *
     * @param query 查询条件
     * @return 物料仓库关系
     */
    List<ItemWarehouseVO> selectItemWarehouseList(ItemWarehouseDTO query);

    /**
     * 根据条件与当前页面权限构建仓库编码到物料选项集合的映射，不进行分页。
     *
     * @param query 关系筛选条件，空对象表示查询全部可访问关系
     * @return 存在匹配关系的仓库及其物料选项，物料按编码去重
     */
    Map<String, List<LabelValue<String>>> selectWarehouseItemMap(ItemWarehouseDTO query);

    /**
     * 校验并新增物料仓库关系。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertItemWarehouse(ItemWarehouseDTO dto);

    /**
     * 校验并更新物料仓库关系。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateItemWarehouse(ItemWarehouseDTO dto);
}
