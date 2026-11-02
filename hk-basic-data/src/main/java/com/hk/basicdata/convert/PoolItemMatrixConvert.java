package com.hk.basicdata.convert;

import com.hk.basicdata.domain.PoolItemMatrix;
import com.hk.basicdata.domain.dto.PoolItemMatrixDTO;
import com.hk.basicdata.domain.vo.PoolItemMatrixVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 消耗矩阵模型转换器。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface PoolItemMatrixConvert extends BaseConvert<PoolItemMatrix, PoolItemMatrixDTO, PoolItemMatrixVO> {
}
