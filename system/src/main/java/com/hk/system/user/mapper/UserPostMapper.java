package com.hk.system.user.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.user.domain.UserPost;

import java.util.List;

/**
 * 用户与岗位关联表 数据层
 *
 * @author hk
 */
public interface UserPostMapper extends BatchMapper<UserPost> {
    /**
     * 通过用户ID删除用户和岗位关联
     *
     * @param userId 用户ID
     * @return 结果
     */
    int deleteUserPostByUserId(Long userId);

    /**
     * 通过岗位ID查询岗位使用数量
     *
     * @param postId 岗位ID
     * @return 结果
     */
    int countUserPostById(Long postId);

    /**
     * 汇总查询已分配用户的岗位标识。
     *
     * @param postIds 待校验岗位标识
     * @return 已分配岗位标识
     */
    List<Long> selectAssignedPostIds(List<Long> postIds);

    /**
     * 批量删除用户和岗位关联
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteUserPost(Long[] ids);

    /**
     * 批量新增用户岗位信息
     *
     * @param userPostList 用户岗位列表
     * @return 结果
     */
    int batchUserPost(List<UserPost> userPostList);
}
