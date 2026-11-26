package com.hk.mps.outsourcing.mapper;

import com.hk.mps.outsourcing.domain.OutsourcingCapacity;
import com.hk.mps.outsourcing.domain.dto.OutsourcingCapacityDTO;
import com.hk.mps.outsourcing.domain.vo.OutsourcingCapacityVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 外协产能主数据访问接口。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
public interface OutsourcingCapacityMapper extends BatchMapper<OutsourcingCapacity> {

    /**
     * 按条件查询外协产能。
     *
     * @param query 查询条件
     * @return 外协产能响应列表
     */
    List<OutsourcingCapacityVO> selectOutsourcingCapacityList(OutsourcingCapacityDTO query);

    /**
     * 按厂家标识精确查找外协产能。
     *
     * @param supplierId 厂家供应商标识
     * @return 匹配外协产能，不存在时为空
     */
    OutsourcingCapacityVO selectBySupplierId(Long supplierId);
}
