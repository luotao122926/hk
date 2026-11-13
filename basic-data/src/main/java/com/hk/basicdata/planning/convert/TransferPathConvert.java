package com.hk.basicdata.planning.convert;

import com.hk.basicdata.planning.domain.TransferPath;
import com.hk.basicdata.planning.domain.dto.TransferPathDTO;
import com.hk.basicdata.planning.domain.vo.TransferPathVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 转运路径模型转换器。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
@Mapper(config = BaseMapperStruct.class)
public interface TransferPathConvert extends BaseConvert<TransferPath, TransferPathDTO, TransferPathVO> {
}

