package com.hk.system.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.domain.MenuPage;
import com.hk.system.domain.vo.MenuPageVO;
import com.hk.system.mapper.MenuPageMapper;
import com.hk.system.service.IMenuPageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuPageServiceImpl extends BaseServiceImpl<MenuPageMapper, MenuPage, MenuPageVO>
        implements IMenuPageService {
    @Resource
    private MenuPageMapper menuPageMapper;

    @Override
    public List<MenuPage> selectMenuPageList(MenuPage query) {
        return queryWithDataPermission(MenuPageMapper.class, "selectMenuPageList",
                () -> menuPageMapper.selectMenuPageList(query));
    }
}
