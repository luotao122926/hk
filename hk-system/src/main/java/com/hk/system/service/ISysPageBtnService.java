package com.hk.system.service;

import com.hk.system.domain.SysPageBtn;

import java.util.List;

/**
 * 系统页面按钮关系查询服务。关系写入由页面服务统一维护。
 */
public interface ISysPageBtnService {
    List<SysPageBtn> selectPageBtnList(SysPageBtn query);
}
