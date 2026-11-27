package com.hk.basicdata.routing.mapper;

import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.dto.RoutingDTO;
import com.hk.basicdata.routing.domain.vo.RoutingVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 工艺路径主数据访问接口。
 *
 * @author hk
 * @date 2026-11-27 09:00:00
 */
public interface RoutingMapper extends BatchMapper<Routing> {

    /**
     * 按条件查询工艺路径。
     *
     * @param query 查询条件
     * @return 工艺路径响应列表
     */
    List<RoutingVO> selectRoutingList(RoutingDTO query);

    /**
     * 按数据库编码比较规则查找工艺路径。
     *
     * @param routingCode 工艺路径编码
     * @return 匹配工艺路径，不存在时为空
     */
    RoutingVO selectByRoutingCode(String routingCode);
}
