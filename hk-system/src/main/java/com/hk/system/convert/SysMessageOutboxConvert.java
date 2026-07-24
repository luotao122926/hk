package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.domain.SysMessageOutbox;
import com.hk.system.domain.dto.SysMessageOutboxQueryDTO;
import com.hk.system.domain.vo.SysMessageOutboxVO;
import org.mapstruct.Mapper;

/**
 * 消息发件箱对象转换器。
 *
 * @author hk
 * @date 2026-07-24 18:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface SysMessageOutboxConvert
        extends BaseConvert<SysMessageOutbox, SysMessageOutboxQueryDTO, SysMessageOutboxVO> {
}
