package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.SysPageBtn;

import java.util.List;

/**
 * 系统页面按钮关系查询服务。关系写入由页面服务统一维护。
 */
public interface ISysPageBtnService extends IService<SysPageBtn> {
    List<SysPageBtn> selectPageBtnList(SysPageBtn query);
}
