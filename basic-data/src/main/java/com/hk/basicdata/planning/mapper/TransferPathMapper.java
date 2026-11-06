package com.hk.basicdata.planning.mapper;

import com.hk.basicdata.planning.domain.TransferPath;
import com.hk.basicdata.planning.domain.dto.TransferPathDTO;
import com.hk.basicdata.planning.domain.vo.TransferPathVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 转运路径数据映射接口。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
public interface TransferPathMapper extends BatchMapper<TransferPath> {

    /**
     * 查询转运路径主数据列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<TransferPathVO> selectTransferPathList(TransferPathDTO query);
}

