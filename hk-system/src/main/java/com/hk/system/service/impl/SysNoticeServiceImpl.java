package com.hk.system.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.system.domain.SysNotice;
import com.hk.system.mapper.SysNoticeMapper;
import com.hk.system.service.ISysNoticeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 公告 服务层实现
 *
 * @author hk
 */
@Service
public class SysNoticeServiceImpl extends ServiceImpl<SysNoticeMapper, SysNotice> implements ISysNoticeService {
    @Resource
    private SysNoticeMapper noticeMapper;

    @Override
    public List<SysNotice> selectNoticeList(SysNotice notice) {
        return noticeMapper.selectNoticeList(notice);
    }
}

