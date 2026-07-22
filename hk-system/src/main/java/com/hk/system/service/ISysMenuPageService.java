package com.hk.system.service;

import com.hk.system.domain.SysMenuPage;

import java.util.List;

/**
 * 系统菜单页面关系查询服务。关系写入由页面服务统一维护。
 */
public interface ISysMenuPageService {
    List<SysMenuPage> selectMenuPageList(SysMenuPage query);
}
