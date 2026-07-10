package com.hk.system.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.SysNotice;

/**
 * 公告 服务层
 *
 * @author hk
 */
public interface ISysNoticeService extends IService<SysNotice> {
    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    List<SysNotice> selectNoticeList(SysNotice notice);
}
