package com.hk.basicdata.service.impl;

import com.hk.basicdata.convert.ToolConvert;
import com.hk.basicdata.domain.Tool;
import com.hk.basicdata.domain.dto.ToolDTO;
import com.hk.basicdata.domain.vo.ToolVO;
import com.hk.basicdata.mapper.ToolMapper;
import com.hk.basicdata.service.IToolService;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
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
public class ToolServiceImpl extends BaseServiceImpl<ToolMapper, Tool, ToolVO> implements IToolService {

    @Resource
    private ToolMapper toolMapper;

    @Resource
    private ToolConvert toolConvert;

    /**
     * 根据条件及当前页面数据权限查询工具信息列表。
     *
     * @param query 查询条件
     * @return 工具信息列表
     */
    @Override
    public List<ToolVO> selectToolList(ToolDTO query) {
        return queryWithDataPermission(ToolMapper.class, "selectToolList", () -> toolMapper.selectToolList(query));
    }

    /**
     * 校验工具代码是否唯一。
     *
     * @param dto 工具信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkToolCodeUnique(ToolDTO dto) {
        Tool tool = toolConvert.toEntity(dto);
        Long currentId = StringUtils.isNull(tool.getId()) ? -1L : tool.getId();
        ToolVO source = toolMapper.selectByToolCode(tool.getToolCode());
        Tool existing = source == null ? null : toolConvert.toEntityFromVo(source);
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
