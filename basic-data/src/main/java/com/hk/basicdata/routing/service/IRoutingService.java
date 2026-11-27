package com.hk.basicdata.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.dto.RoutingDTO;
import com.hk.basicdata.routing.domain.vo.RoutingVO;
import java.util.List;

/**
 * 工艺路径主数据业务接口。
 *
 * @author hk
 * @date 2026-11-27 09:00:00
 */
public interface IRoutingService extends IService<Routing> {

    /**
     * 按页面数据权限查询工艺路径。
     *
     * @param query 查询条件
     * @return 工艺路径响应列表
     */
    List<RoutingVO> selectRoutingList(RoutingDTO query);

    /**
     * 按工艺路径主键查询完整路径，路径头执行权限校验，步骤、工序及工序资源池子查询不执行权限过滤。
     *
     * @param routingId 工艺路径主键
     * @return 完整工艺路径，不存在或无权限时返回空
     * @throws ServiceException 主键为空或不是正整数时抛出
     */
    RoutingVO selectRoutingDetailById(Long routingId);

    /**
     * 校验字段和编码唯一性后新增工艺路径。
     *
     * @param dto 工艺路径数据
     * @return 是否新增成功
     * @throws ServiceException 字段校验失败或路径编码已存在时抛出
     */
    boolean insertRouting(RoutingDTO dto);

    /**
     * 校验记录和编码唯一性后修改工艺路径。
     *
     * @param dto 工艺路径数据
     * @return 是否修改成功
     * @throws ServiceException 记录不存在、字段不合法或路径编码重复时抛出
     */
    boolean updateRouting(RoutingDTO dto);
}
