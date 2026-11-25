package com.hk.basicdata.routing.mapper;

import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.routing.domain.dto.StandardRoutingDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 标准工序主数据访问接口。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
public interface StandardRoutingMapper extends BatchMapper<StandardRouting> {

    /**
     * 按条件查询标准工序。
     *
     * @param query 查询条件
     * @return 标准工序响应列表
     */
    List<StandardRoutingVO> selectStandardRoutingList(StandardRoutingDTO query);

    /**
     * 按数据库编码比较规则查找标准工序。
     *
     * @param standardRoutingCode 标准工序编码
     * @return 匹配标准工序，不存在时为空
     */
    StandardRoutingVO selectByStandardRoutingCode(String standardRoutingCode);
}
