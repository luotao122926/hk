package com.hk.system.resource.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.resource.domain.MenuPage;
import com.hk.system.resource.domain.vo.MenuPageVO;
import com.hk.system.resource.mapper.MenuPageMapper;
import com.hk.system.resource.service.IMenuPageService;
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
