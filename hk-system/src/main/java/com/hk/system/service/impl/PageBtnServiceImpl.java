package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.system.domain.PageBtn;
import com.hk.system.mapper.PageBtnMapper;
import com.hk.system.service.IPageBtnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PageBtnServiceImpl extends ServiceImpl<PageBtnMapper, PageBtn>
        implements IPageBtnService {
    @Resource
    private PageBtnMapper pageBtnMapper;

    @Override
    public List<PageBtn> selectPageBtnList(PageBtn query) {
        return pageBtnMapper.selectPageBtnList(query);
    }
}
