package com.hk.basicdata.service;

import com.hk.basicdata.domain.InTransitInventory;
import com.hk.basicdata.domain.dto.InTransitInventoryDTO;
import com.hk.basicdata.domain.vo.InTransitInventoryVO;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * 在途库存业务接口。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
public interface IInTransitInventoryService extends IService<InTransitInventory> {

    /**
     * 查询权限范围内的在途库存。
     *
     * @param query 查询条件
     * @return 查询结果
     */
    List<InTransitInventoryVO> selectInTransitInventoryList(InTransitInventoryDTO query);

    /**
     * 校验关联及唯一性后保存在途库存。
     *
     * @param dto 待保存数据
     * @param update 是否修改
     * @return 保存结果
     */
    boolean saveInTransitInventory(InTransitInventoryDTO dto, boolean update);
}


