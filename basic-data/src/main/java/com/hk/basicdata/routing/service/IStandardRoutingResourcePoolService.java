package com.hk.basicdata.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.routing.domain.StandardRoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.StandardRoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingResourcePoolVO;
import java.util.List;

/**
 * 标准工序资源池主数据业务接口。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
public interface IStandardRoutingResourcePoolService extends IService<StandardRoutingResourcePool> {

    /**
     * 按页面数据权限查询标准工序资源池。
     *
     * @param query 查询条件
     * @return 标准工序资源池响应列表
     */
    List<StandardRoutingResourcePoolVO> selectStandardRoutingResourcePoolList(StandardRoutingResourcePoolDTO query);

    /**
     * 校验字段、标准工序关联及标准工序与资源池组合唯一性后新增关联。
     *
     * @param dto 标准工序资源池数据
     * @return 是否新增成功
     */
    boolean insertStandardRoutingResourcePool(StandardRoutingResourcePoolDTO dto);

    /**
     * 校验记录、标准工序关联及标准工序与资源池组合唯一性后修改关联。
     *
     * @param dto 标准工序资源池数据
     * @return 是否修改成功
     */
    boolean updateStandardRoutingResourcePool(StandardRoutingResourcePoolDTO dto);
}
