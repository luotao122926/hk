package com.hk.system.notice.service;

import com.hk.system.notice.domain.dto.NoticeDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.api.notice.domain.dto.SystemNoticePublishDTO;
import com.hk.system.notice.domain.Notice;

import java.util.List;

/**
 * 系统通知公告服务。
 *
 * @author hk
 * @date 2026-09-23 13:49:21
 */
public interface INoticeService extends IService<Notice> {
    /**
     * 查询公告列表。
     *
     * @param notice 公告信息
     * @return 公告集合
     */
    List<Notice> selectNoticeList(NoticeDTO notice);

    /**
     * 幂等发布一条定向系统通知。
     *
     * @param request 系统通知发布数据
     * @return 是否发布成功，重复来源通知同样返回成功
     */
    boolean publishSystemNotice(SystemNoticePublishDTO request);
}
