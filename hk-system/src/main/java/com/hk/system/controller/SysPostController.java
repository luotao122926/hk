package com.hk.system.controller;

import java.util.List;

import com.hk.common.core.utils.poi.ExcelUtil;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.annotation.RequiresPermissions;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.SysPost;
import com.hk.system.service.ISysPostService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 宀椾綅淇℃伅鎿嶄綔澶勭悊
 *
 * @author hk
 */
@RestController
@RequestMapping("/post")
public class SysPostController extends BaseController {
    @Resource
    private ISysPostService postService;

    /**
     * 鑾峰彇宀椾綅鍒楄〃
     */
    @RequiresPermissions("hk-system:post:list")
    @GetMapping("/list")
    public TableDataInfo list(SysPost post) {
        startPage();
        List<SysPost> list = postService.selectPostList(post);
        return getDataTable(list);
    }

    @Log(title = "宀椾綅绠＄悊", businessType = BusinessType.EXPORT)
    @RequiresPermissions("hk-system:post:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysPost post) {
        List<SysPost> list = postService.selectPostList(post);
        ExcelUtil<SysPost> util = new ExcelUtil<>(SysPost.class);
        util.exportExcel(response, list, "宀椾綅鏁版嵁");
    }

    /**
     * 鏍规嵁宀椾綅缂栧彿鑾峰彇璇︾粏淇℃伅
     */
    @RequiresPermissions("hk-system:post:query")
    @GetMapping(value = "/{postId}")
    public AjaxResult getInfo(@PathVariable Long postId) {
        return success(postService.getById(postId));
    }

    /**
     * 鏂板宀椾綅
     */
    @RequiresPermissions("hk-system:post:add")
    @Log(title = "宀椾綅绠＄悊", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysPost post) {
        if (!postService.checkPostNameUnique(post)) {
            return error("鏂板宀椾綅'" + post.getPostName() + "'澶辫触锛屽矖浣嶅悕绉板凡瀛樺湪");
        } else if (!postService.checkPostCodeUnique(post)) {
            return error("鏂板宀椾綅'" + post.getPostName() + "'澶辫触锛屽矖浣嶇紪鐮佸凡瀛樺湪");
        }
        post.setCreateBy(SecurityUtils.getUsername());
        return toAjax(postService.save(post));
    }

    /**
     * 淇敼宀椾綅
     */
    @RequiresPermissions("hk-system:post:edit")
    @Log(title = "宀椾綅绠＄悊", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysPost post) {
        if (!postService.checkPostNameUnique(post)) {
            return error("淇敼宀椾綅'" + post.getPostName() + "'澶辫触锛屽矖浣嶅悕绉板凡瀛樺湪");
        } else if (!postService.checkPostCodeUnique(post)) {
            return error("淇敼宀椾綅'" + post.getPostName() + "'澶辫触锛屽矖浣嶇紪鐮佸凡瀛樺湪");
        }
        post.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(postService.updateById(post));
    }

    /**
     * 鍒犻櫎宀椾綅
     */
    @RequiresPermissions("hk-system:post:remove")
    @Log(title = "宀椾綅绠＄悊", businessType = BusinessType.DELETE)
    @DeleteMapping("/{postIds}")
    public AjaxResult remove(@PathVariable Long[] postIds) {
        return toAjax(postService.deletePostByIds(postIds));
    }

    /**
     * 鑾峰彇宀椾綅閫夋嫨妗嗗垪琛?
     */
    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        List<SysPost> posts = postService.selectPostAll();
        return success(posts);
    }
}

