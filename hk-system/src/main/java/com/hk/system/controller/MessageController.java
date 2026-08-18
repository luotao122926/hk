package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.system.convert.MessageOutboxConvert;
import com.hk.system.domain.MessageOutbox;
import com.hk.system.domain.dto.MessageOutboxQueryDTO;
import com.hk.system.domain.vo.MessageOutboxVO;
import com.hk.system.service.IMessageService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 消息发件箱管理接口。
 *
 * @author hk
 * @date 2026-07-24 18:30:00
 */
@RestController
@RequestMapping("/message")
public class MessageController extends BaseController {
    /**
     * 消息数据服务。
     */
    @Resource
    private IMessageService messageService;

    /**
     * 消息发件箱对象转换器。
     */
    @Resource
    private MessageOutboxConvert outboxConvert;

    /**
     * 查询消息发件箱列表。
     *
     * @param query 查询条件
     * @return 分页消息列表
     */
    @GetMapping("/list")
    public TableDataInfo list(MessageOutboxQueryDTO query) {
        startPage();
        List<MessageOutbox> list = messageService.selectOutboxList(query);
        List<MessageOutboxVO> voList = outboxConvert.toVoList(list);
        return getDataTable(list, voList);
    }

    /**
     * 重新发送消息。
     *
     * @param outboxId 发件箱主键
     * @return 操作结果
     */
    @Log(title = "消息发件箱", businessType = BusinessType.UPDATE)
    @PostMapping("/resend/{outboxId}")
    public AjaxResult resend(@PathVariable Long outboxId) {
        return toAjax(messageService.resendOutbox(outboxId));
    }
}
