package com.hk.basicdata.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.routing.domain.RoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.RoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.RoutingResourcePoolVO;
import java.util.List;

/**
 * 工序资源池主数据业务接口。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
public interface IRoutingResourcePoolService extends IService<RoutingResourcePool> {

    /**
     * 按页面数据权限查询工序资源池。
     *
     * @param query 查询条件
     * @return 工序资源池响应列表
     */
    List<RoutingResourcePoolVO> selectRoutingResourcePoolList(RoutingResourcePoolDTO query);

    /**
     * 校验字段、工序关联及工序与资源池组合唯一性后新增关联。
     *
     * @param dto 工序资源池数据
     * @return 是否新增成功
     */
    boolean insertRoutingResourcePool(RoutingResourcePoolDTO dto);

    /**
     * 校验记录、工序关联及工序与资源池组合唯一性后修改关联。
     *
     * @param dto 工序资源池数据
     * @return 是否修改成功
     */
    boolean updateRoutingResourcePool(RoutingResourcePoolDTO dto);
}
