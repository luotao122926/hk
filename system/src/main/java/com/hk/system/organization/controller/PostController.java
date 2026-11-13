package com.hk.system.organization.controller;

import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.organization.domain.Post;
import com.hk.system.organization.domain.dto.PostDTO;
import com.hk.system.organization.service.IPostService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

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
    private com.hk.system.organization.convert.PostConvert postConvert;

    /**
     * 获取岗位列表
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody PostDTO query) {
        startPage();
        List<Post> list = postService.selectPostList(query);
        return getDataTable(list, postConvert.toVoList(list));
    }

    /**
     * 根据岗位编号获取详细信息
     */
    @GetMapping(value = "/getInfo/{postId}")
    public AjaxResult<?> getInfo(@PathVariable Long postId) {
        return success(postConvert.toVo(postService.getById(postId)));
    }

    /**
     * 新增岗位
     */
    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody PostDTO request) {
        Post post = postConvert.toEntity(request);
        if (!postService.checkPostNameUnique(post.getPostName())) {
            return error("新增岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        } else if (!postService.checkPostCodeUnique(post.getPostCode())) {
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
    public AjaxResult<?> edit(@Validated @RequestBody PostDTO request) {
        Post post = postConvert.toEntity(request);
        Post original = post.getId() == null ? null
                : postService.getById(post.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getPostName(), post.getPostName())
                && !postService.checkPostNameUnique(post.getPostName())) {
            return error("修改岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        } else if (!Objects.equals(original.getPostCode(), post.getPostCode())
                && !postService.checkPostCodeUnique(post.getPostCode())) {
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
    public AjaxResult<?> remove(@PathVariable Long[] postIds) {
        return toAjax(postService.deletePostByIds(postIds));
    }

    /**
     * 获取岗位选择框列表
     */
    @GetMapping("/optionSelect")
    public AjaxResult<?> optionSelect() {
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
    @PostMapping("/options")
    public AjaxResult<?> options(@RequestBody PostDTO query, @RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Post> list = postService.selectPostList(query);
        return success(getLabelValuePage(list, currentPage, item ->
                new LabelValue<>(item.getPostName() + "（" + item.getPostCode() + "）", item.getId())));
    }
}
