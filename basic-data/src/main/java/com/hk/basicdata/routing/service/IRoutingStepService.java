package com.hk.basicdata.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.RoutingStepVO;
import java.util.List;

/**
 * 工艺路径步骤主数据业务接口。
 *
 * @author hk
 * @date 2026-11-27 10:20:00
 */
public interface IRoutingStepService extends IService<RoutingStep> {

    /**
     * 按页面数据权限查询工艺路径步骤。
     *
     * @param query 查询条件
     * @return 工艺路径步骤响应列表
     */
    List<RoutingStepVO> selectRoutingStepList(RoutingStepDTO query);

    /**
     * 校验来源、路径位置及路径内工序唯一性后新增工艺路径步骤。
     *
     * @param dto 工艺路径步骤数据
     * @return 是否新增成功
     * @throws ServiceException 来源或字段不合法、路径顺序号或工序关联重复时抛出
     */
    boolean insertRoutingStep(RoutingStepDTO dto);

    /**
     * 校验记录、来源、路径位置及路径内工序唯一性后修改工艺路径步骤。
     *
     * @param dto 工艺路径步骤数据
     * @return 是否修改成功
     * @throws ServiceException 记录或来源不存在、字段不合法、路径顺序号或工序关联重复时抛出
     */
    boolean updateRoutingStep(RoutingStepDTO dto);
}
