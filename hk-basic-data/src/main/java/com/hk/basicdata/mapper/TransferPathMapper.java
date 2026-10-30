package com.hk.basicdata.mapper;

import com.hk.basicdata.domain.TransferPath;
import com.hk.basicdata.domain.dto.TransferPathDTO;
import com.hk.basicdata.domain.vo.TransferPathVO;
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

