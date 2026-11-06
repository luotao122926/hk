package com.hk.system.permission.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.permission.domain.DataScope;

/**
 * 角色数据权限主表数据访问接口，通用查询与批量写入由 BatchMapper 提供。
 *
 * @author hk
 * @date 2026-10-14 15:00:00
 */
public interface DataScopeMapper extends BatchMapper<DataScope> {
}

