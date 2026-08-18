package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.Notice;

import java.util.List;

/**
 * 公告 服务层
 *
 * @author hk
 */
public interface INoticeService extends IService<Notice> {
    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    List<Notice> selectNoticeList(Notice notice);
}
