package com.hk.basicdata.planning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.planning.domain.TransferPath;
import com.hk.basicdata.planning.domain.dto.TransferPathDTO;
import com.hk.basicdata.planning.domain.vo.TransferPathVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 转运路径业务接口。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
public interface ITransferPathService extends IService<TransferPath> {

    /**
     * 查询应用页面数据权限的转运路径列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<TransferPathVO> selectTransferPathList(TransferPathDTO query);

    /**
     * 校验关联并新增转运路径。
     *
     * @param dto 业务数据
     * @return 是否新增成功
     * @throws ServiceException 关联或字段校验失败时抛出
     */
    boolean insertTransferPath(TransferPathDTO dto);

    /**
     * 校验关联并更新转运路径。
     *
     * @param dto 业务数据
     * @return 是否更新成功
     * @throws ServiceException 记录不存在或校验失败时抛出
     */
    boolean updateTransferPath(TransferPathDTO dto);
}

