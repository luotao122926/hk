package com.hk.system.organization.mapper;

import com.hk.system.organization.domain.dto.PostDTO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.organization.domain.Post;

import java.util.List;

/**
 * 岗位信息 数据层
 *
 * @author hk
 */
public interface PostMapper extends BatchMapper<Post> {
    /**
     * 查询岗位数据集合
     *
     * @param post 岗位信息
     * @return 岗位数据集合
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
     * 查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    List<Post> selectPostsByUserName(String userName);

    /**
     * 校验岗位名称
     *
     * @param postName 岗位名称
     * @return 结果
     */
    Post checkPostNameUnique(String postName);

    /**
     * 校验岗位编码
     *
     * @param postCode 岗位编码
     * @return 结果
     */
    Post checkPostCodeUnique(String postCode);
}
