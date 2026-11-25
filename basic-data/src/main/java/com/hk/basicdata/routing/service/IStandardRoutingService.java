package com.hk.basicdata.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.routing.domain.dto.StandardRoutingDTO;
import com.hk.basicdata.routing.domain.vo.StandardRoutingVO;
import java.util.List;

/**
 * 标准工序主数据业务接口。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
public interface IStandardRoutingService extends IService<StandardRouting> {

    /**
     * 按页面数据权限查询标准工序。
     *
     * @param query 查询条件
     * @return 标准工序响应列表
     */
    List<StandardRoutingVO> selectStandardRoutingList(StandardRoutingDTO query);

    /**
     * 校验字段和编码唯一性后新增标准工序。
     *
     * @param dto 标准工序数据
     * @return 是否新增成功
     */
    boolean insertStandardRouting(StandardRoutingDTO dto);

    /**
     * 校验记录和编码唯一性后修改标准工序。
     *
     * @param dto 标准工序数据
     * @return 是否修改成功
     */
    boolean updateStandardRouting(StandardRoutingDTO dto);
}
