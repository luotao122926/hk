package com.hk.system.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.user.domain.UserPreference;

/**
 * 用户个性化配置服务。
 *
 * @author hk
 * @date 2026-09-07 00:00:00
 */
public interface IUserPreferenceService extends IService<UserPreference> {

    /**
     * 查询指定用户的个性化配置。
     *
     * @param userId        用户标识
     * @param preferenceKey 配置键
     * @return 用户个性化配置，不存在时返回空
     */
    UserPreference selectPreference(Long userId, String preferenceKey);

    /**
     * 保存指定用户的个性化配置。
     *
     * @param preference 用户个性化配置，用户标识和配置键用于定位唯一记录
     * @return 保存成功时返回 true
     */
    boolean savePreference(UserPreference preference);
}
