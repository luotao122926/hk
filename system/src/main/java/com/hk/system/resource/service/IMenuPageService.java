package com.hk.system.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.resource.domain.MenuPage;

import java.util.List;

/**
 * 系统菜单页面关系查询服务。关系写入由页面服务统一维护。
 */
public interface IMenuPageService extends IService<MenuPage> {
    List<MenuPage> selectMenuPageList(MenuPage query);
}
