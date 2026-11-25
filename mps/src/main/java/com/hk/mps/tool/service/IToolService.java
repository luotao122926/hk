package com.hk.mps.tool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.mps.tool.domain.Tool;
import com.hk.mps.tool.domain.dto.ToolDTO;
import com.hk.mps.tool.domain.vo.ToolVO;
import java.util.List;

/**
 * 模具工装主数据业务接口。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
public interface IToolService extends IService<Tool> {

    /**
     * 按页面数据权限查询模具工装。
     *
     * @param query 查询条件
     * @return 模具工装响应列表
     */
    List<ToolVO> selectToolList(ToolDTO query);

    /**
     * 校验字段和编码唯一性后新增模具工装。
     *
     * @param dto 模具工装数据
     * @return 是否新增成功
     */
    boolean insertTool(ToolDTO dto);

    /**
     * 校验记录和编码唯一性后修改模具工装。
     *
     * @param dto 模具工装数据
     * @return 是否修改成功
     */
    boolean updateTool(ToolDTO dto);
}
