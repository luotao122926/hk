package com.hk.basicdata.supplier.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.basicdata.supplier.domain.Supplier;
import com.hk.basicdata.supplier.domain.dto.SupplierDTO;
import com.hk.basicdata.supplier.domain.vo.SupplierVO;

import java.util.List;

/**
 * 供应商持久化接口。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
public interface SupplierMapper extends BatchMapper<Supplier> {

    /**
     * 按条件查询供应商。
     *
     * @param query 查询条件
     * @return 完整业务数据
     */
    List<SupplierVO> selectSupplierList(SupplierDTO query);

    /**
     * 根据供应商编码和组织编码精确定位唯一记录，空组织作为同一组。
     *
     * @param query 供应商编码和组织编码查询条件
     * @return 已有供应商，不存在时为空
     */
    SupplierVO selectBySupplierCodeAndOrgCode(SupplierDTO query);
}

