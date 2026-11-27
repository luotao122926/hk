package com.hk.basicdata.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.routing.domain.OperationResourcePool;
import com.hk.basicdata.routing.domain.dto.OperationResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.OperationResourcePoolVO;
import java.util.List;

/**
 * 工序资源池主数据业务接口。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
public interface IOperationResourcePoolService extends IService<OperationResourcePool> {

    /**
     * 按页面数据权限查询工序资源池。
     *
     * @param query 查询条件
     * @return 工序资源池响应列表
     */
    List<OperationResourcePoolVO> selectOperationResourcePoolList(OperationResourcePoolDTO query);

    /**
     * 校验字段、工序关联及工序与资源池组合唯一性后新增关联。
     *
     * @param dto 工序资源池数据
     * @return 是否新增成功
     */
    boolean insertOperationResourcePool(OperationResourcePoolDTO dto);

    /**
     * 校验记录、工序关联及工序与资源池组合唯一性后修改关联。
     *
     * @param dto 工序资源池数据
     * @return 是否修改成功
     */
    boolean updateOperationResourcePool(OperationResourcePoolDTO dto);
}
