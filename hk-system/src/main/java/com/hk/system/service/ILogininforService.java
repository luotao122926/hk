package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.api.domain.dto.LogininforDTO;
import com.hk.system.domain.Logininfor;

import java.util.List;

/**
 * 系统访问日志情况信息 服务层
 *
 * @author hk
 */
public interface ILogininforService extends IService<Logininfor> {
    /**
     * 查询系统登录日志集合
     *
     * @param query 登录日志查询条件
     * @return 登录记录集合
     */
    List<Logininfor> selectLogininforList(LogininforDTO query);

    /**
     * 清空系统登录日志
     */
    void cleanLogininfor();
}
