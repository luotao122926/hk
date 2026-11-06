package com.hk.system.organization.service;

import com.hk.system.organization.domain.dto.PostDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.organization.domain.Post;

import java.util.List;

/**
 * 岗位信息 服务层
 *
 * @author hk
 */
public interface IPostService extends IService<Post> {
    /**
     * 查询岗位信息集合
     *
     * @param post 岗位信息
     * @return 岗位列表
     */
    List<Post> selectPostList(PostDTO post);

    /**
     * 查询所有岗位
     *
     * @return 岗位列表
     */
    List<Post> selectPostAll();

    /**
     * 根据用户ID获取岗位选择框列表
     *
     * @param userId 用户ID
     * @return 选中岗位ID列表
     */
    List<Long> selectPostListByUserId(Long userId);

    /**
     * 仅根据岗位名称校验唯一性，不排除当前记录。
     *
     * @param postName 岗位名称
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkPostNameUnique(String postName);

    /**
     * 仅根据岗位编码校验唯一性，不排除当前记录。
     *
     * @param postCode 岗位编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkPostCodeUnique(String postCode);

    /**
     * 通过岗位ID查询岗位使用数量
     *
     * @param postId 岗位ID
     * @return 结果
     */
    int countUserPostById(Long postId);

    /**
     * 批量删除岗位信息
     *
     * @param postIds 需要删除的岗位ID
     * @return 结果
     */
    int deletePostByIds(Long[] postIds);
}
