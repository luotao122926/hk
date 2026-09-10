package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.api.domain.dto.LogininforDTO;
import com.hk.system.domain.Logininfor;

import java.util.List;

/**
 * 系统访问日志情况信息 数据层
 *
 * @author hk
 */
public interface LogininforMapper extends BatchMapper<Logininfor> {
    /**
     * 查询系统登录日志集合
     *
     * @param query 登录日志查询条件
     * @return 登录记录集合
     */
    List<Logininfor> selectLogininforList(LogininforDTO query);

    /**
     * 清空系统登录日志
     *
     * @return 结果
     */
    int cleanLogininfor();
}
