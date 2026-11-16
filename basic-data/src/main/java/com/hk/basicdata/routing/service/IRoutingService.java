package com.hk.basicdata.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.dto.RoutingDTO;
import com.hk.basicdata.routing.domain.vo.RoutingVO;
import java.util.List;

/**
 * 工序主数据业务接口。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
public interface IRoutingService extends IService<Routing> {

    /**
     * 按页面数据权限查询工序。
     *
     * @param query 查询条件
     * @return 工序响应列表
     */
    List<RoutingVO> selectRoutingList(RoutingDTO query);

    /**
     * 校验字段和编码唯一性后新增工序。
     *
     * @param dto 工序数据
     * @return 是否新增成功
     */
    boolean insertRouting(RoutingDTO dto);

    /**
     * 校验记录和编码唯一性后修改工序。
     *
     * @param dto 工序数据
     * @return 是否修改成功
     */
    boolean updateRouting(RoutingDTO dto);
}
