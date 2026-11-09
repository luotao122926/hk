package com.hk.basicdata.resource.service.impl;

import com.hk.basicdata.resource.domain.Tool;
import com.hk.basicdata.resource.domain.dto.ToolDTO;
import com.hk.basicdata.resource.domain.vo.ToolVO;
import com.hk.basicdata.resource.mapper.ToolMapper;
import com.hk.basicdata.resource.service.IToolService;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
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
public class ToolServiceImpl extends BaseServiceImpl<ToolMapper, Tool, ToolVO> implements IToolService {

    @Resource
    private ToolMapper toolMapper;

    /**
     * 根据条件及当前页面数据权限查询工具信息列表。
     *
     * @param query 查询条件
     * @return 工具信息列表
     */
    @Override
    public List<ToolVO> selectToolList(ToolDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectToolList", () -> toolMapper.selectToolList(query));
    }

    /**
     * 仅根据工具代码校验唯一性，不排除当前记录。
     *
     * @param toolCode 工具代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkToolCodeUnique(String toolCode) {
        return toolMapper.selectByToolCode(toolCode) == null;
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
