package com.hk.system.service.impl;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.domain.vo.PostVO;
import com.hk.system.domain.Post;
import com.hk.system.mapper.PostMapper;
import com.hk.system.mapper.UserPostMapper;
import com.hk.system.service.IPostService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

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
    public List<Post> selectPostList(Post post) {
        return postMapper.selectPostList(post);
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
        for (Long postId : postIds) {
            Post post = getById(postId);
            if (countUserPostById(postId) > 0) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", post.getPostName()));
            }
        }
        return removeBatchByIds(Arrays.asList(postIds)) ? postIds.length : 0;
    }
}

