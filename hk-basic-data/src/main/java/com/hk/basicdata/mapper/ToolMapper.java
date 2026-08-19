package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.basicdata.domain.Tool;

import java.util.List;

/**
 * 工具信息数据访问接口。
 *
 * @author hk
 * @date 2026-08-19 11:40:00
 */
public interface ToolMapper extends BaseMapper<Tool> {

    /**
     * 根据条件查询工具信息列表。
     *
     * @param tool 查询条件
     * @return 工具信息列表
     */
    List<Tool> selectToolList(Tool tool);

    /**
     * 根据工具代码查询工具信息。
     *
     * @param toolCode 工具代码
     * @return 工具信息，不存在时返回空
     */
    Tool selectByToolCode(String toolCode);
}
