package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.domain.SysMessageConsume;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息消费记录数据访问接口。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Mapper
public interface SysMessageConsumeMapper extends BaseMapper<SysMessageConsume> {
}
