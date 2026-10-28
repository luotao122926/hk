package com.hk.system.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.api.domain.dto.LogininforDTO;
import com.hk.system.api.domain.vo.LogininforVO;
import com.hk.system.domain.Logininfor;
import com.hk.system.mapper.LogininforMapper;
import com.hk.system.service.ILogininforService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统访问日志情况信息 服务层处理
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Service
public class LogininforServiceImpl extends BaseServiceImpl<LogininforMapper, Logininfor, LogininforVO> implements ILogininforService {

    @Resource
    private LogininforMapper logininforMapper;

    /**
     * 查询系统登录日志集合
     *
     * @param query 登录日志查询条件
     * @return 登录记录集合
     */
    @Override
    public List<Logininfor> selectLogininforList(LogininforDTO query) {
        return logininforMapper.selectLogininforList(query);
    }

    /**
     * 清空系统登录日志
     */
    @Override
    public void cleanLogininfor() {
        logininforMapper.cleanLogininfor();
    }
}

