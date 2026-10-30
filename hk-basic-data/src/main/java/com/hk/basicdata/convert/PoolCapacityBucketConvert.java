package com.hk.basicdata.convert;

import com.hk.basicdata.domain.PoolCapacityBucket;
import com.hk.basicdata.domain.dto.PoolCapacityBucketDTO;
import com.hk.basicdata.domain.vo.PoolCapacityBucketVO;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 池产能桶模型转换器。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface PoolCapacityBucketConvert extends BaseConvert<PoolCapacityBucket, PoolCapacityBucketDTO, PoolCapacityBucketVO> {
}
