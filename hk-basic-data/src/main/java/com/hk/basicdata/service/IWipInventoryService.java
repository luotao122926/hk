package com.hk.basicdata.service;

import com.hk.basicdata.domain.WipInventory;
import com.hk.basicdata.domain.dto.WipInventoryDTO;
import com.hk.basicdata.domain.vo.WipInventoryVO;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * 在制库存业务接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface IWipInventoryService extends IService<WipInventory> {

    /**
     * 查询权限范围内的在制库存。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    List<WipInventoryVO> selectWipInventoryList(WipInventoryDTO query);

    /**
     * 校验关联及唯一性后保存在制库存。
     *
     * @param dto 待保存数据
     * @param update 是否修改
     * @return 保存结果
     */
    boolean saveWipInventory(WipInventoryDTO dto, boolean update);
}


