package com.hk.system.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.domain.PageBtn;
import com.hk.system.domain.vo.PageBtnVO;
import com.hk.system.mapper.PageBtnMapper;
import com.hk.system.service.IPageBtnService;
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
