package com.hk.basicdata.resource.mapper;

import com.hk.basicdata.resource.domain.Tool;
import com.hk.basicdata.resource.domain.dto.ToolDTO;
import com.hk.basicdata.resource.domain.vo.ToolVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 工具信息数据访问接口。
 *
 * @author hk
 * @date 2026-08-19 11:40:00
 */
public interface ToolMapper extends BatchMapper<Tool> {

    /**
     * 根据查询条件查询工具信息列表。
     *
     * @param query 查询条件
     * @return 工具信息列表
     */
    List<ToolVO> selectToolList(ToolDTO query);

    /**
     * 根据工具代码查询工具信息。
     *
     * @param toolCode 工具代码
     * @return 工具信息，不存在时返回空
     */
    ToolVO selectByToolCode(String toolCode);
}
