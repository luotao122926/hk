package com.hk.system.controller;

import java.util.List;

import com.hk.common.core.text.Convert;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.annotation.RequiresPermissions;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.SysNotice;
import com.hk.system.service.ISysNoticeReadService;
import com.hk.system.service.ISysNoticeService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 鍏憡 淇℃伅鎿嶄綔澶勭悊
 *
 * @author hk
 */
@RestController
@RequestMapping("/notice")
public class SysNoticeController extends BaseController {
    @Resource
    private ISysNoticeService noticeService;

    @Resource
    private ISysNoticeReadService noticeReadService;

    /**
     * 鑾峰彇閫氱煡鍏憡鍒楄〃
     */
    @RequiresPermissions("hk-system:notice:list")
    @GetMapping("/list")
    public TableDataInfo list(SysNotice notice) {
        startPage();
        List<SysNotice> list = noticeService.selectNoticeList(notice);
        return getDataTable(list);
    }

    /**
     * 鏍规嵁閫氱煡鍏憡缂栧彿鑾峰彇璇︾粏淇℃伅
     */
    @GetMapping(value = "/{noticeId}")
    public AjaxResult getInfo(@PathVariable Long noticeId) {
        return success(noticeService.getById(noticeId));
    }

    /**
     * 鏂板閫氱煡鍏憡
     */
    @RequiresPermissions("hk-system:notice:add")
    @Log(title = "閫氱煡鍏憡", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysNotice notice) {
        notice.setCreateBy(SecurityUtils.getUsername());
        return toAjax(noticeService.save(notice));
    }

    /**
     * 淇敼閫氱煡鍏憡
     */
    @RequiresPermissions("hk-system:notice:edit")
    @Log(title = "閫氱煡鍏憡", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysNotice notice) {
        notice.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(noticeService.updateById(notice));
    }

    /**
     * 棣栭〉椤堕儴鍏憡鍒楄〃
     */
    @GetMapping("/listTop")
    @ResponseBody
    public AjaxResult listTop() {
        Long userId = SecurityUtils.getUserId();
        List<SysNotice> list = noticeReadService.selectNoticeListWithReadStatus(userId, 5);
        long unreadCount = list.stream().filter(n -> !n.getIsRead()).count();
        AjaxResult result = AjaxResult.success(list);
        result.put("unreadCount", unreadCount);
        return result;
    }

    /**
     * 鏍囪鍏憡宸茶
     */
    @PostMapping("/markRead")
    @ResponseBody
    public AjaxResult markRead(Long noticeId) {
        Long userId = SecurityUtils.getUserId();
        noticeReadService.markRead(noticeId, userId);
        return success();
    }

    /**
     * 鎵归噺鏍囪宸茶
     */
    @PostMapping("/markReadAll")
    @ResponseBody
    public AjaxResult markReadAll(String ids) {
        Long userId = SecurityUtils.getUserId();
        Long[] noticeIds = Convert.toLongArray(ids);
        noticeReadService.markReadBatch(userId, noticeIds);
        return success();
    }

    /**
     * 宸茶鐢ㄦ埛鍒楄〃鏁版嵁
     */
    @RequiresPermissions("hk-system:notice:list")
    @GetMapping("/readUsers/list")
    @ResponseBody
    public TableDataInfo readUsersList(Long noticeId, String searchValue) {
        startPage();
        List<?> list = noticeReadService.selectReadUsersByNoticeId(noticeId, searchValue);
        return getDataTable(list);
    }

    /**
     * 鍒犻櫎閫氱煡鍏憡
     */
    @RequiresPermissions("hk-system:notice:remove")
    @Log(title = "閫氱煡鍏憡", businessType = BusinessType.DELETE)
    @DeleteMapping("/{noticeIds}")
    public AjaxResult remove(@PathVariable Long[] noticeIds) {
        noticeReadService.deleteByNoticeIds(noticeIds);
        return toAjax(noticeService.removeBatchByIds(List.of(noticeIds)));
    }
}

