package com.hk.system.service.impl;

import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.system.domain.MenuPage;
import com.hk.system.mapper.MenuPageMapper;
import com.hk.system.service.IMenuPageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuPageServiceImpl extends BatchServiceImpl<MenuPageMapper, MenuPage>
        implements IMenuPageService {
    @Resource
    private MenuPageMapper menuPageMapper;

    @Override
    public List<MenuPage> selectMenuPageList(MenuPage query) {
        return menuPageMapper.selectMenuPageList(query);
    }
}
