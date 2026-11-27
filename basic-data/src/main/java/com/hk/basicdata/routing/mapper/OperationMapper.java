package com.hk.basicdata.routing.mapper;

import com.hk.basicdata.routing.domain.Operation;
import com.hk.basicdata.routing.domain.dto.OperationDTO;
import com.hk.basicdata.routing.domain.vo.OperationVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 工序主数据访问接口。
 *
 * @author hk
 * @date 2026-11-27 11:15:00
 */
public interface OperationMapper extends BatchMapper<Operation> {

    /**
     * 按条件查询工序。
     *
     * @param query 查询条件
     * @return 工序响应列表
     */
    List<OperationVO> selectOperationList(OperationDTO query);

    /**
     * 按数据库编码比较规则查找工序。
     *
     * @param operationCode 工序编码
     * @return 匹配工序，不存在时为空
     */
    OperationVO selectByOperationCode(String operationCode);
}
