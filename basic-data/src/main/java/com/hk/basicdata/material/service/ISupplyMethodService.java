package com.hk.basicdata.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.material.domain.SupplyMethod;
import com.hk.basicdata.material.domain.dto.SupplyMethodDTO;
import com.hk.basicdata.material.domain.vo.SupplyMethodVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 物料供应方法业务接口。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
public interface ISupplyMethodService extends IService<SupplyMethod> {

    /**
     * 查询应用页面数据权限的物料供应方法列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<SupplyMethodVO> selectSupplyMethodList(SupplyMethodDTO query);

    /**
     * 校验关联并新增物料供应方法。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联或字段校验失败时抛出
     */
    boolean insertSupplyMethod(SupplyMethodDTO dto);

    /**
     * 校验关联并更新物料供应方法。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateSupplyMethod(SupplyMethodDTO dto);
}


