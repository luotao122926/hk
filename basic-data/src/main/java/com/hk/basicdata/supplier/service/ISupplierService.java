package com.hk.basicdata.supplier.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.supplier.domain.Supplier;
import com.hk.basicdata.supplier.domain.dto.SupplierDTO;
import com.hk.basicdata.supplier.domain.vo.SupplierVO;

import java.util.List;

/**
 * 供应商业务接口。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
public interface ISupplierService extends IService<Supplier> {

    /**
     * 查询受页面数据权限管控的供应商。
     *
     * @param query 查询条件
     * @return 业务数据列表
     */
    List<SupplierVO> selectSupplierList(SupplierDTO query);

    /**
     * 校验并新增供应商。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertSupplier(SupplierDTO dto);

    /**
     * 校验并更新供应商。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateSupplier(SupplierDTO dto);
}
