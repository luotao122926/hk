package com.hk.basicdata.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.resource.domain.Tool;
import com.hk.basicdata.resource.domain.dto.ToolDTO;
import com.hk.basicdata.resource.domain.vo.ToolVO;

import java.util.List;

/**
 * 工具信息服务。
 *
 * @author hk
 * @date 2026-08-19 11:40:00
 */
public interface IToolService extends IService<Tool> {

    /**
     * 根据条件查询工具信息列表。
     *
     * @param query 查询条件
     * @return 工具信息列表
     */
    List<ToolVO> selectToolList(ToolDTO query);

    /**
     * 仅根据工具代码校验唯一性，不排除当前记录。
     *
     * @param toolCode 工具代码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkToolCodeUnique(String toolCode);

    /**
     * 批量删除工具信息。
     *
     * @param ids 工具标识数组
     * @return 删除的数据量
     */
    int deleteToolByIds(Long[] ids);
}
