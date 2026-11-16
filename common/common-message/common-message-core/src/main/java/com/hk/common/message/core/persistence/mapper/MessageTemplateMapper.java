package com.hk.common.message.core.persistence.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.message.core.persistence.domain.MessageTemplate;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息模板数据访问接口。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Mapper
public interface MessageTemplateMapper extends BatchMapper<MessageTemplate> {
}
