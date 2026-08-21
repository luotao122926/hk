package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.basicdata.domain.Equipment;

import java.util.List;

/**
 * 璁惧淇℃伅鏁版嵁璁块棶鎺ュ彛銆? *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
public interface EquipmentMapper extends BatchMapper<Equipment> {

    /**
     * 鏍规嵁鏉′欢鏌ヨ璁惧淇℃伅鍒楄〃銆?     *
     * @param equipment 鏌ヨ鏉′欢
     * @return 璁惧淇℃伅鍒楄〃
     */
    List<Equipment> selectEquipmentList(Equipment equipment);

    /**
     * 鏍规嵁璁惧浠ｇ爜鏌ヨ璁惧淇℃伅銆?     *
     * @param equipmentCode 璁惧浠ｇ爜
     * @return 璁惧淇℃伅锛屼笉瀛樺湪鏃惰繑鍥炵┖
     */
    Equipment selectByEquipmentCode(String equipmentCode);
}
