package com.hk.system.user.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.user.domain.UserFavoritePage;
import com.hk.system.user.domain.vo.UserFavoritePageVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户页面收藏数据访问接口。
 *
 * @author hk
 * @date 2026-08-24 00:00:00
 */
public interface UserFavoritePageMapper extends BatchMapper<UserFavoritePage> {

    /**
     * 查询用户有效的页面收藏数据。
     *
     * @param userId 用户标识
     * @return 页面收藏列表
     */
    List<UserFavoritePageVO> selectFavoritePageViews(@Param("userId") Long userId);

    /**
     * 查询用户指定的有效页面收藏数据。
     *
     * @param userId     用户标识
     * @param favoriteId 收藏标识
     * @return 页面收藏数据，不存在时返回空
     */
    UserFavoritePageVO selectFavoritePageView(@Param("userId") Long userId,
                                              @Param("favoriteId") Long favoriteId);

    /**
     * 查询用户下一个收藏显示顺序。
     *
     * @param userId 用户标识
     * @return 下一个显示顺序
     */
    int selectNextOrderNum(@Param("userId") Long userId);
}
