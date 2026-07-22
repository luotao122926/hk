package com.hk.system.service;

import com.hk.system.domain.SysPageColumn;

import java.util.List;

/**
 * 系统页面列关系查询服务。关系写入由页面服务统一维护。
 */
public interface ISysPageColumnService {
    List<SysPageColumn> selectPageColumnList(SysPageColumn query);
}
