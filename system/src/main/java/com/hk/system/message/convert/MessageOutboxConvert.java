package com.hk.system.message.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.common.message.core.persistence.domain.MessageOutbox;
import com.hk.system.message.domain.dto.MessageOutboxQueryDTO;
import com.hk.system.message.domain.vo.MessageOutboxVO;
import org.mapstruct.Mapper;

/**
 * 消息发件箱对象转换器。
 *
 * @author hk
 * @date 2026-07-24 18:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface MessageOutboxConvert
        extends BaseConvert<MessageOutbox, MessageOutboxQueryDTO, MessageOutboxVO> {
}
