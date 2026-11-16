package com.hk.basicdata.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.RoutingStepVO;
import java.util.List;

/**
 * 工艺路径主数据业务接口。
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
public interface IRoutingStepService extends IService<RoutingStep> {

    /**
     * 按页面数据权限查询工艺路径。
     *
     * @param query 查询条件
     * @return 工艺路径响应列表
     */
    List<RoutingStepVO> selectRoutingStepList(RoutingStepDTO query);

    /**
     * 校验字段、工序关联及路径位置唯一性后新增步骤。
     *
     * @param dto 工艺路径数据
     * @return 是否新增成功
     */
    boolean insertRoutingStep(RoutingStepDTO dto);

    /**
     * 校验记录、工序关联及路径位置唯一性后修改步骤。
     *
     * @param dto 工艺路径数据
     * @return 是否修改成功
     */
    boolean updateRoutingStep(RoutingStepDTO dto);
}
