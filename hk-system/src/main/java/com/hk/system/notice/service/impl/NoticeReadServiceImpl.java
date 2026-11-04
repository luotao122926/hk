package com.hk.system.notice.service.impl;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.sql.SqlUtil;
import com.hk.system.notice.domain.Notice;
import com.hk.system.notice.domain.NoticeRead;
import com.hk.system.notice.domain.vo.NoticeReadVO;
import com.hk.system.notice.mapper.NoticeReadMapper;
import com.hk.system.notice.service.INoticeReadService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 公告已读记录 服务层实现
 *
 * @author hk
 */
@Service
public class NoticeReadServiceImpl extends BaseServiceImpl<NoticeReadMapper, NoticeRead, NoticeReadVO>
        implements INoticeReadService {


    @Resource
    private NoticeReadMapper noticeReadMapper;

    /**
     * 标记已读
     */
    @Override
    public void markRead(Long noticeId, Long userId) {
        NoticeRead record = new NoticeRead();
        record.setNoticeId(noticeId);
        record.setUserId(userId);
        SqlUtil.fillInsertFields(record);
        noticeReadMapper.insertNoticeRead(record);
    }

    /**
     * 查询某用户未读公告数量
     */
    @Override
    public int selectUnreadCount(Long userId) {
        return noticeReadMapper.selectUnreadCount(userId);
    }

    /**
     * 查询公告列表并标记当前用户已读状态
     */
    @Override
    public List<Notice> selectNoticeListWithReadStatus(Long userId, int limit) {
        return noticeReadMapper.selectNoticeListWithReadStatus(userId, limit);
    }

    /**
     * 批量标记已读
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markReadBatch(Long userId, Long[] noticeIds) {
        if (noticeIds == null || noticeIds.length == 0) {
            return;
        }
        List<NoticeRead> records = new ArrayList<>();
        for (Long noticeId : noticeIds) {
            NoticeRead record = new NoticeRead();
            record.setNoticeId(noticeId);
            record.setUserId(userId);
            records.add(record);
        }
        SqlUtil.fillInsertFields(records);
        for (int offset = 0; offset < records.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            noticeReadMapper.insertNoticeReadBatch(records.subList(offset,
                    Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, records.size())));
        }
    }

    /**
     * 查询已阅读某公告的用户列表
     */
    @Override
    public List<Map<String, Object>> selectReadUsersByNoticeId(Long noticeId, String searchValue) {
        return noticeReadMapper.selectReadUsersByNoticeId(noticeId, searchValue);
    }

    /**
     * 删除公告时清理对应已读记录
     */
    @Override
    public void deleteByNoticeIds(Long[] noticeIds) {
        noticeReadMapper.deleteByNoticeIds(noticeIds);
    }


}

