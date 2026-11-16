package com.hk.system.organization.service.impl;

import com.hk.system.organization.domain.dto.PostDTO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.system.organization.domain.Post;
import com.hk.system.organization.domain.vo.PostVO;
import com.hk.system.organization.mapper.PostMapper;
import com.hk.system.user.mapper.UserPostMapper;
import com.hk.system.organization.service.IPostService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

/**
 * 岗位信息 服务层处理
 *
 * @author hk
 */
@Service
public class PostServiceImpl extends BaseServiceImpl<PostMapper, Post, PostVO> implements IPostService {
    @Resource
    private PostMapper postMapper;

    @Resource
    private UserPostMapper userPostMapper;

    @Override
    public List<Post> selectPostList(PostDTO post) {
        return queryWithDataPermission(post != null && post.isSkipDataPermission(), "selectPostList",
                () -> postMapper.selectPostList(post));
    }

    @Override
    public List<Post> selectPostAll() {
        return postMapper.selectPostAll();
    }

    @Override
    public List<Long> selectPostListByUserId(Long userId) {
        return postMapper.selectPostListByUserId(userId);
    }

    /**
     * 仅根据岗位名称校验唯一性，不排除当前记录。
     *
     * @param postName 岗位名称
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkPostNameUnique(String postName) {
        return postMapper.checkPostNameUnique(postName) == null;
    }

    /**
     * 仅根据岗位编码校验唯一性，不排除当前记录。
     *
     * @param postCode 岗位编码
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkPostCodeUnique(String postCode) {
        return postMapper.checkPostCodeUnique(postCode) == null;
    }

    @Override
    public int countUserPostById(Long postId) {
        return userPostMapper.countUserPostById(postId);
    }

    @Override
    public int deletePostByIds(Long[] postIds) {
        List<Long> ids = Arrays.asList(postIds);
        List<Post> posts = BatchQueryUtils.query(ids, batch -> postMapper.selectList(
                Wrappers.<Post>lambdaQuery().in(Post::getId, batch)));
        Set<Long> assigned = new HashSet<>(BatchQueryUtils.query(ids, userPostMapper::selectAssignedPostIds));
        for (Post post : posts) {
            if (assigned.contains(post.getId())) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", post.getPostName()));
            }
        }
        return removeBatchByIds(Arrays.asList(postIds)) ? postIds.length : 0;
    }
}

