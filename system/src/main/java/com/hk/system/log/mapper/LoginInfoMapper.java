package com.hk.system.log.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.api.log.domain.dto.LoginInfoDTO;
import com.hk.system.api.log.domain.vo.LoginInfoVO;
import com.hk.system.log.domain.LoginInfo;

import java.util.List;

/**
 * 系统访问日志情况信息 数据层
 *
 * @author hk
 * @date 2026-11-02 10:30:00
 */
public interface LoginInfoMapper extends BatchMapper<LoginInfo> {

    /**
     * 查询系统登录日志集合
     *
     * @param query 登录日志查询条件
     * @return 登录记录集合
     */
    List<LoginInfoVO> selectLoginInfoList(LoginInfoDTO query);

    /**
     * 清空系统登录日志
     *
     * @return 结果
     */
    int cleanLoginInfo();
}
