package com.hk.system.controller;

import com.hk.common.core.model.LabelValue;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.Post;
import com.hk.system.domain.dto.PostDTO;
import com.hk.system.service.IPostService;
import com.hk.system.service.excel.PostExcelService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 岗位信息操作处理
 *
 * @author hk
 */
@RestController
@RequestMapping("/post")
public class PostController extends BaseController {
    @Resource
    private IPostService postService;
    @Resource
    private PostExcelService excelService;

    @Resource
    private com.hk.system.convert.PostConvert postConvert;

    /**
     * 获取岗位列表
     */
    @GetMapping("/list")
    public TableDataInfo list(PostDTO query) {
        Post post = postConvert.toEntity(query);
        startPage();
        List<Post> list = postService.selectPostList(post);
        return getDataTable(list, postConvert.toVoList(list));
    }

    @Log(title = "岗位管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PostDTO query) {
        excelService.export(response, excelService.selectExportData(postConvert.toEntity(query)));
    }

    /**
     * 根据岗位编号获取详细信息
     */
    @GetMapping(value = "/getInfo/{postId}")
    public AjaxResult getInfo(@PathVariable Long postId) {
        return success(postConvert.toVo(postService.getById(postId)));
    }

    /**
     * 新增岗位
     */
    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@Validated @RequestBody PostDTO request) {
        Post post = postConvert.toEntity(request);
        if (!postService.checkPostNameUnique(post)) {
            return error("新增岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        } else if (!postService.checkPostCodeUnique(post)) {
            return error("新增岗位'" + post.getPostName() + "'失败，岗位编码已存在");
        }
        post.setCreateBy(SecurityUtils.getUsername());
        return toAjax(postService.save(post));
    }

    /**
     * 修改岗位
     */
    @Log(title = "岗位管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult edit(@Validated @RequestBody PostDTO request) {
        Post post = postConvert.toEntity(request);
        if (!postService.checkPostNameUnique(post)) {
            return error("修改岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        } else if (!postService.checkPostCodeUnique(post)) {
            return error("修改岗位'" + post.getPostName() + "'失败，岗位编码已存在");
        }
        post.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(postService.updateById(post));
    }

    /**
     * 删除岗位
     */
    @Log(title = "岗位管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{postIds}")
    public AjaxResult remove(@PathVariable Long[] postIds) {
        return toAjax(postService.deletePostByIds(postIds));
    }

    /**
     * 获取岗位选择框列表
     */
    @GetMapping("/optionselect")
    public AjaxResult optionselect() {
        List<Post> posts = postService.selectPostAll();
        return success(postConvert.toVoList(posts));
    }

    /**
     * 分页查询岗位下拉选项。
     *
     * @param query   岗位查询条件
     * @param pageNum 页码
     * @return 岗位下拉分页数据
     */
    @GetMapping("/options")
    public AjaxResult options(PostDTO query, @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Post> list = postService.selectPostList(postConvert.toEntity(query));
        return success(getLabelValuePage(list, currentPage, item ->
                new LabelValue<>(item.getPostName() + "（" + item.getPostCode() + "）", item.getPostId())));
    }
}
