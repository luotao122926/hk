package com.hk.system.service.impl;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.system.api.domain.dto.SystemNoticePublishDTO;
import com.hk.system.domain.Notice;
import com.hk.system.mapper.NoticeMapper;
import com.hk.system.service.INoticeService;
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
public class NoticeServiceImpl extends BatchServiceImpl<NoticeMapper, Notice> implements INoticeService {

    /**
     * 通知正常状态。
     */
    private static final String NORMAL_STATUS = "0";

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
    public List<Notice> selectNoticeList(Notice notice) {
        return noticeMapper.selectNoticeList(notice);
    }

    /**
     * 幂等发布一条定向系统通知。
     *
     * @param request 系统通知发布数据
     * @return 是否发布成功，重复来源通知同样返回成功
     */
    @Override
    public boolean publishSystemNotice(SystemNoticePublishDTO request) {
        validatePublishRequest(request);
        Notice notice = new Notice();
        notice.setNoticeTitle(truncate(request.title().trim(), MAX_TITLE_LENGTH));
        notice.setNoticeType(NOTICE_TYPE);
        notice.setNoticeContent(request.content());
        notice.setStatus(NORMAL_STATUS);
        notice.setSourceType(request.sourceType().trim().toUpperCase(Locale.ROOT));
        notice.setSourceId(request.sourceId().trim());
        notice.setReceiverIdsJson(writeReceiverIds(request.receiverIds()));
        notice.setTargetUrl(StringUtils.trimToNull(request.targetUrl()));
        notice.setCreateBy("system");
        notice.setCreateTime(new Date());
        try {
            return noticeMapper.insert(notice) > 0;
        } catch (DuplicateKeyException ignored) {
            return true;
        }
    }

    /**
     * 校验内部系统通知发布数据。
     *
     * @param request 系统通知发布数据
     * @throws ServiceException 发布数据不完整时抛出
     */
    private void validatePublishRequest(SystemNoticePublishDTO request) {
        if (request == null
                || StringUtils.isBlank(request.sourceType())
                || StringUtils.isBlank(request.sourceId())
                || StringUtils.isBlank(request.title())
                || request.receiverIds().stream().noneMatch(StringUtils::isNotBlank)) {
            throw new ServiceException("系统定向通知的来源、标题和接收人不能为空");
        }
    }

    /**
     * 序列化去重后的接收用户标识。
     *
     * @param receiverIds 接收用户标识集合
     * @return 接收用户标识 JSON
     * @throws ServiceException 接收用户标识无法序列化时抛出
     */
    private String writeReceiverIds(List<String> receiverIds) {
        List<String> normalizedReceiverIds = receiverIds.stream()
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .distinct()
                .toList();
        try {
            return objectMapper.writeValueAsString(normalizedReceiverIds);
        } catch (Exception exception) {
            throw new ServiceException("系统通知接收人序列化失败");
        }
    }

    /**
     * 将文本限制在数据库字段长度内。
     *
     * @param value 文本值
     * @param maxLength 最大长度
     * @return 限长后的文本
     */
    private String truncate(String value, int maxLength) {
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}

