package com.hk.system.service.impl;

import com.hk.system.domain.SysMenuPage;
import com.hk.system.mapper.SysMenuPageMapper;
import com.hk.system.service.ISysMenuPageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysMenuPageServiceImpl implements ISysMenuPageService {
    @Resource
    private SysMenuPageMapper menuPageMapper;

    @Override
    public List<SysMenuPage> selectMenuPageList(SysMenuPage query) {
        return menuPageMapper.selectMenuPageList(query);
    }
}
