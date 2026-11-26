package com.hk.mps.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.mps.routing.domain.ItemRoutingStage;
import com.hk.mps.routing.domain.dto.ItemRoutingStageDTO;
import com.hk.mps.routing.domain.vo.ItemRoutingStageVO;
import java.util.List;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.api.domain.vo.ItemSnapshotApiVO;

/**
 * 物料工艺路线主数据业务接口。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
public interface IItemRoutingStageService extends IService<ItemRoutingStage> {

    /**
     * 按页面数据权限查询物料工艺路线。
     *
     * @param query 查询条件
     * @return 物料工艺路线响应列表
     */
    List<ItemRoutingStageVO> selectItemRoutingStageList(ItemRoutingStageDTO query);

    /**
     * 校验字段和组合唯一性后新增物料工艺路线。
     *
     * @param dto 物料工艺路线数据
     * @return 是否新增成功
     * @throws ServiceException 物料或工艺段不存在、组合重复或字段不合法时抛出
     */
    boolean insertItemRoutingStage(ItemRoutingStageDTO dto);

    /**
     * 校验记录和组合唯一性后修改物料工艺路线。
     *
     * @param dto 物料工艺路线数据
     * @return 是否修改成功
     * @throws ServiceException 记录不存在、物料或工艺段不存在、组合冲突或字段不合法时抛出
     */
    boolean updateItemRoutingStage(ItemRoutingStageDTO dto);

    /**
     * 分批读取路线关联的物料快照。
     *
     * @param itemCodes 物料编码集合
     * @return 物料标识、编码和名称
     * @throws ServiceException 物料远程查询失败时抛出
     */
    List<ItemSnapshotApiVO> selectItemSnapshots(List<String> itemCodes);
}
