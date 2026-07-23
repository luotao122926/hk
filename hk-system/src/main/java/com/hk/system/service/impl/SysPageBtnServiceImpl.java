package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.system.domain.SysPageBtn;
import com.hk.system.mapper.SysPageBtnMapper;
import com.hk.system.service.ISysPageBtnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysPageBtnServiceImpl extends ServiceImpl<SysPageBtnMapper, SysPageBtn>
        implements ISysPageBtnService {
    @Resource
    private SysPageBtnMapper pageBtnMapper;

    @Override
    public List<SysPageBtn> selectPageBtnList(SysPageBtn query) {
        return pageBtnMapper.selectPageBtnList(query);
    }
}
