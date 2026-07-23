package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.system.domain.SysPageColumn;
import com.hk.system.mapper.SysPageColumnMapper;
import com.hk.system.service.ISysPageColumnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysPageColumnServiceImpl extends ServiceImpl<SysPageColumnMapper, SysPageColumn>
        implements ISysPageColumnService {
    @Resource
    private SysPageColumnMapper pageColumnMapper;

    @Override
    public List<SysPageColumn> selectPageColumnList(SysPageColumn query) {
        return pageColumnMapper.selectPageColumnList(query);
    }
}
