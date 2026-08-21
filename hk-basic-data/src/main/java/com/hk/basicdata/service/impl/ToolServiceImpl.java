package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.basicdata.domain.Tool;
import com.hk.basicdata.mapper.ToolMapper;
import com.hk.basicdata.service.IToolService;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 工具信息服务实现。
 *
 * @author hk
 * @date 2026-08-19 11:40:00
 */
@Service
public class ToolServiceImpl extends ServiceImpl<ToolMapper, Tool> implements IToolService {

    /**
     * 工具信息数据访问接口。
     */
    @Resource
    private ToolMapper toolMapper;

    /**
     * 根据条件查询工具信息列表。
     *
     * @param tool 查询条件
     * @return 工具信息列表
     */
    @Override
    public List<Tool> selectToolList(Tool tool) {
        return toolMapper.selectToolList(tool);
    }

    /**
     * 校验工具代码是否唯一。
     *
     * @param tool 工具信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkToolCodeUnique(Tool tool) {
        Long currentId = StringUtils.isNull(tool.getId()) ? -1L : tool.getId();
        Tool existing = toolMapper.selectByToolCode(tool.getToolCode());
        return StringUtils.isNull(existing) || existing.getId().longValue() == currentId.longValue();
    }

    /**
     * 批量删除工具信息。
     *
     * @param ids 工具标识数组
     * @return 删除的数据量
     */
    @Override
    public int deleteToolByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
