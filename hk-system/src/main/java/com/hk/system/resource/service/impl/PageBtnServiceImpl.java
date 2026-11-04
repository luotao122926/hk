package com.hk.system.resource.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.resource.domain.PageBtn;
import com.hk.system.resource.domain.vo.PageBtnVO;
import com.hk.system.resource.mapper.PageBtnMapper;
import com.hk.system.resource.service.IPageBtnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PageBtnServiceImpl extends BaseServiceImpl<PageBtnMapper, PageBtn, PageBtnVO>
        implements IPageBtnService {
    @Resource
    private PageBtnMapper pageBtnMapper;

    @Override
    public List<PageBtn> selectPageBtnList(PageBtn query) {
        return queryWithDataPermission(PageBtnMapper.class, "selectPageBtnList",
                () -> pageBtnMapper.selectPageBtnList(query));
    }
}
