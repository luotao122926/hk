package com.hk.system.resource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.resource.domain.PageBtn;

import java.util.List;

/**
 * 系统页面按钮关系查询服务。关系写入由页面服务统一维护。
 */
public interface IPageBtnService extends IService<PageBtn> {
    List<PageBtn> selectPageBtnList(PageBtn query);
}
