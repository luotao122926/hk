package com.hk.system.notice.mapper;

import com.hk.system.notice.domain.dto.NoticeDTO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.notice.domain.Notice;

import java.util.List;

/**
 * 通知公告表 数据层
 *
 * @author hk
 */
public interface NoticeMapper extends BatchMapper<Notice> {
    /**
     * 查询公告列表
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    List<Notice> selectNoticeList(NoticeDTO notice);
}
