package com.hk.system.notice.controller;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.system.api.notice.domain.dto.SystemNoticePublishDTO;
import com.hk.system.notice.service.INoticeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统通知内部发布接口。
 *
 * @author hk
 * @date 2026-09-23 13:49:21
 */
@RestController
public class NoticeInternalController {

    @Resource
    private INoticeService noticeService;

    /**
     * 幂等发布一条定向系统通知。
     *
     * @param request 系统通知发布数据
     * @return 是否发布成功
     */
    @PostMapping("/internal/notice/publish")
    public AjaxResult<Boolean> publish(@RequestBody SystemNoticePublishDTO request) {
        return AjaxResult.ok(noticeService.publishSystemNotice(request));
    }
}
