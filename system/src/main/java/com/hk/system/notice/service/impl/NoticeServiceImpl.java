package com.hk.system.notice.service.impl;

import com.hk.system.notice.domain.dto.NoticeDTO;
import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.api.notice.domain.dto.SystemNoticePublishDTO;
import com.hk.system.notice.domain.Notice;
import com.hk.system.notice.domain.vo.NoticeVO;
import com.hk.system.notice.mapper.NoticeMapper;
import com.hk.system.notice.service.INoticeService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 系统通知公告服务实现。
 *
 * @author hk
 * @date 2026-09-23 13:49:21
 */
@Service
public class NoticeServiceImpl extends BaseServiceImpl<NoticeMapper, Notice, NoticeVO> implements INoticeService {

    /**
     * 通知正常状态。
     */
    private static final String NORMAL_STATUS = CommonStatus.ENABLED.getCode();

    /**
     * 通知类型编码。
     */
    private static final String NOTICE_TYPE = "1";

    /**
     * 系统通知标题最大长度。
     */
    private static final int MAX_TITLE_LENGTH = 50;

    @Resource
    private NoticeMapper noticeMapper;

    @Resource
    private ObjectMapper objectMapper;

    /**
     * 查询公告列表。
     *
     * @param notice 公告查询条件
     * @return 公告集合
     */
    @Override
    public List<Notice> selectNoticeList(NoticeDTO notice) {
        return queryWithDataPermission(notice != null && notice.isSkipDataPermission(), "selectNoticeList",
                () -> noticeMapper.selectNoticeList(notice));
    }

    /**
     * 幂等发布一条定向系统通知。
     *
     * @param request 系统通知发布数据
     * @return 是否发布成功，重复来源通知同样返回成功
     */
    @Override
    public boolean publishSystemNotice(SystemNoticePublishDTO request) {
        if (request == null
                || StringUtils.isBlank(request.sourceType())
                || StringUtils.isBlank(request.sourceId())
                || StringUtils.isBlank(request.title())
                || request.receiverIds().stream().noneMatch(StringUtils::isNotBlank)) {
            throw new ServiceException("系统定向通知的来源、标题和接收人不能为空");
        }
        Notice notice = new Notice();
        String title = request.title().trim();
        notice.setNoticeTitle(title.length() <= MAX_TITLE_LENGTH ? title : title.substring(0, MAX_TITLE_LENGTH));
        notice.setNoticeType(NOTICE_TYPE);
        notice.setNoticeContent(request.content());
        notice.setStatus(NORMAL_STATUS);
        notice.setSourceType(request.sourceType().trim().toUpperCase(Locale.ROOT));
        notice.setSourceId(request.sourceId().trim());
        List<String> normalizedReceiverIds = request.receiverIds().stream()
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .distinct()
                .toList();
        try {
            notice.setReceiverIdsJson(objectMapper.writeValueAsString(normalizedReceiverIds));
        } catch (Exception exception) {
            throw new ServiceException("系统通知接收人序列化失败");
        }
        notice.setTargetUrl(StringUtils.trimToNull(request.targetUrl()));
        notice.setCreateBy("system");
        notice.setCreateTime(new Date());
        try {
            return noticeMapper.insert(notice) > 0;
        } catch (DuplicateKeyException ignored) {
            return true;
        }
    }

}

