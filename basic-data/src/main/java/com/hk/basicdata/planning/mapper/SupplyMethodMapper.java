package com.hk.basicdata.planning.mapper;

import com.hk.basicdata.planning.domain.SupplyMethod;
import com.hk.basicdata.planning.domain.dto.SupplyMethodDTO;
import com.hk.basicdata.planning.domain.vo.SupplyMethodVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 物料供应方法数据映射接口。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
public interface SupplyMethodMapper extends BatchMapper<SupplyMethod> {

    /**
     * 查询物料供应方法主数据列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<SupplyMethodVO> selectSupplyMethodList(SupplyMethodDTO query);
}


