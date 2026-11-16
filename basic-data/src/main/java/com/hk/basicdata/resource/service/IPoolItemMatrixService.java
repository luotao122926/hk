package com.hk.basicdata.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.resource.domain.PoolItemMatrix;
import com.hk.basicdata.resource.domain.dto.PoolItemMatrixDTO;
import com.hk.basicdata.resource.domain.vo.PoolItemMatrixVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 消耗矩阵业务接口。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
public interface IPoolItemMatrixService extends IService<PoolItemMatrix> {

    /**
     * 查询消耗矩阵列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<PoolItemMatrixVO> selectPoolItemMatrixList(PoolItemMatrixDTO query);

    /**
     * 校验关联、唯一性及字段后新增消耗矩阵。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     * @throws ServiceException 关联、字段或唯一性校验失败时抛出
     */
    boolean insertPoolItemMatrix(PoolItemMatrixDTO dto);

    /**
     * 校验关联、唯一性及字段后更新消耗矩阵。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updatePoolItemMatrix(PoolItemMatrixDTO dto);
}
