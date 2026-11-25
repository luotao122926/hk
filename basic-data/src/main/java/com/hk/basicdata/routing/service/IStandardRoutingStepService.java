package com.hk.basicdata.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.routing.domain.StandardRoutingStep;
import com.hk.basicdata.routing.domain.dto.StandardRoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingStepVO;
import java.util.List;

/**
 * 标准工艺路径主数据业务接口。
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
public interface IStandardRoutingStepService extends IService<StandardRoutingStep> {

    /**
     * 按页面数据权限查询标准工艺路径。
     *
     * @param query 查询条件
     * @return 标准工艺路径响应列表
     */
    List<StandardRoutingStepVO> selectStandardRoutingStepList(StandardRoutingStepDTO query);

    /**
     * 校验字段、标准工序关联及路径位置唯一性后新增步骤。
     *
     * @param dto 标准工艺路径数据
     * @return 是否新增成功
     */
    boolean insertStandardRoutingStep(StandardRoutingStepDTO dto);

    /**
     * 校验记录、标准工序关联及路径位置唯一性后修改步骤。
     *
     * @param dto 标准工艺路径数据
     * @return 是否修改成功
     */
    boolean updateStandardRoutingStep(StandardRoutingStepDTO dto);
}
