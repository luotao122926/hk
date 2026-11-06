package com.hk.basicdata.organization.mapper;

import com.hk.basicdata.organization.domain.Warehouse;
import com.hk.basicdata.organization.domain.dto.WarehouseDTO;
import com.hk.basicdata.organization.domain.vo.WarehouseVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 浠撳簱淇℃伅鏁版嵁璁块棶鎺ュ彛銆? *
 *
 * @author hk
 * @date 2026-08-18 16:36:00
 */
public interface WarehouseMapper extends BatchMapper<Warehouse> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ浠撳簱鍒楄〃銆?     *
     *
     * @param query 查询条件
     * @return 浠撳簱淇℃伅鍒楄〃
     */
    List<WarehouseVO> selectWarehouseList(WarehouseDTO query);

    /**
     * 鏍规嵁浠撳簱浠ｇ爜鏌ヨ浠撳簱淇℃伅銆?     *
     *
     * @param warehouseCode 浠撳簱浠ｇ爜
     * @return 浠撳簱淇℃伅锛屼笉瀛樺湪鏃惰繑鍥炵┖
     */
    WarehouseVO selectByWarehouseCode(String warehouseCode);
}
