package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.SysMenuPage;

import java.util.List;

/**
 * 系统菜单页面关系查询服务。关系写入由页面服务统一维护。
 */
public interface ISysMenuPageService extends IService<SysMenuPage> {
    List<SysMenuPage> selectMenuPageList(SysMenuPage query);
}
