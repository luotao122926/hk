package com.hk.mps.tool.mapper;

import com.hk.mps.tool.domain.Tool;
import com.hk.mps.tool.domain.dto.ToolDTO;
import com.hk.mps.tool.domain.vo.ToolVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 模具工装主数据访问接口。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
public interface ToolMapper extends BatchMapper<Tool> {

    /**
     * 按条件查询模具工装。
     *
     * @param query 查询条件
     * @return 模具工装响应列表
     */
    List<ToolVO> selectToolList(ToolDTO query);

    /**
     * 按数据库编码比较规则查找模具工装。
     *
     * @param toolCode 模具工装编码
     * @return 匹配模具工装，不存在时为空
     */
    ToolVO selectByToolCode(String toolCode);
}
