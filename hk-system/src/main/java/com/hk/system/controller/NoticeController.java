package com.hk.system.controller;

import com.hk.common.core.model.LabelValue;
import com.hk.common.core.text.Convert;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.Notice;
import com.hk.system.domain.dto.NoticeDTO;
import com.hk.system.service.INoticeReadService;
import com.hk.system.service.INoticeService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告 信息操作处理
 *
 * @author hk
 */
@RestController
@RequestMapping("/notice")
public class NoticeController extends BaseController {
    @Resource
    private INoticeService noticeService;

    @Resource
    private com.hk.system.convert.NoticeConvert noticeConvert;

    @Resource
    private INoticeReadService noticeReadService;

    /**
     * 获取通知公告列表
     */
    @GetMapping("/list")
    public TableDataInfo list(NoticeDTO query) {
        Notice notice = noticeConvert.toEntity(query);
        startPage();
        List<Notice> list = noticeService.selectNoticeList(notice);
        return getDataTable(list, noticeConvert.toVoList(list));
    }

    /**
     * 分页查询公告下拉选项。
     *
     * @param query   公告查询条件
     * @param pageNum 页码
     * @return 公告下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult<Object> options(NoticeDTO query, @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Notice> list = noticeService.selectNoticeList(noticeConvert.toEntity(query));
        return success(getLabelValuePage(list, currentPage,
                item -> new LabelValue<>(item.getNoticeTitle(), item.getNoticeId())));
    }

    /**
     * 根据通知公告编号获取详细信息
     */
    @GetMapping(value = "/getInfo/{noticeId}")
    public AjaxResult<Object> getInfo(@PathVariable Long noticeId) {
        return success(noticeConvert.toVo(noticeService.getById(noticeId)));
    }

    /**
     * 新增通知公告
     */
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<Object> add(@Validated @RequestBody NoticeDTO request) {
        Notice notice = noticeConvert.toEntity(request);
        notice.setCreateBy(SecurityUtils.getUsername());
        return toAjax(noticeService.save(notice));
    }

    /**
     * 修改通知公告
     */
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<Object> edit(@Validated @RequestBody NoticeDTO request) {
        Notice notice = noticeConvert.toEntity(request);
        notice.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(noticeService.updateById(notice));
    }

    /**
     * 首页顶部公告列表
     */
    @GetMapping("/listTop")
    @ResponseBody
    public AjaxResult<Object> listTop() {
        Long userId = SecurityUtils.getUserId();
        List<Notice> list = noticeReadService.selectNoticeListWithReadStatus(userId, 5);
        long unreadCount = list.stream().filter(n -> !n.getIsRead()).count();
        AjaxResult<Object> result = AjaxResult.success(noticeConvert.toVoList(list));
        result.put("unreadCount", unreadCount);
        return result;
    }

    /**
     * 标记公告已读
     */
    @PostMapping("/markRead")
    @ResponseBody
    public AjaxResult<Object> markRead(Long noticeId) {
        Long userId = SecurityUtils.getUserId();
        noticeReadService.markRead(noticeId, userId);
        return success();
    }

    /**
     * 批量标记已读
     */
    @PostMapping("/markReadAll")
    @ResponseBody
    public AjaxResult<Object> markReadAll(String ids) {
        Long userId = SecurityUtils.getUserId();
        Long[] noticeIds = Convert.toLongArray(ids);
        noticeReadService.markReadBatch(userId, noticeIds);
        return success();
    }

    /**
     * 已读用户列表数据
     */
    @GetMapping("/readUsers/list")
    @ResponseBody
    public TableDataInfo readUsersList(Long noticeId, String searchValue) {
        startPage();
        List<?> list = noticeReadService.selectReadUsersByNoticeId(noticeId, searchValue);
        return getDataTable(list);
    }

    /**
     * 删除通知公告
     */
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{noticeIds}")
    public AjaxResult<Object> remove(@PathVariable Long[] noticeIds) {
        noticeReadService.deleteByNoticeIds(noticeIds);
        return toAjax(noticeService.removeBatchByIds(List.of(noticeIds)));
    }
}
