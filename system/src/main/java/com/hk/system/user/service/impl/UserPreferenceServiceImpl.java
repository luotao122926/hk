package com.hk.system.user.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.user.domain.UserPreference;
import com.hk.system.user.domain.vo.UserPreferenceVO;
import com.hk.system.user.mapper.UserPreferenceMapper;
import com.hk.system.user.service.IUserPreferenceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 用户个性化配置服务实现。
 *
 * @author hk
 * @date 2026-09-07 00:00:00
 */
@Service
public class UserPreferenceServiceImpl
        extends BaseServiceImpl<UserPreferenceMapper, UserPreference, UserPreferenceVO>
        implements IUserPreferenceService {


    /**
     * 查询指定用户的个性化配置。
     *
     * @param userId        用户标识
     * @param preferenceKey 配置键
     * @return 用户个性化配置，不存在时返回空
     */
    @Override
    public UserPreference selectPreference(Long userId, String preferenceKey) {
        return lambdaQuery()
                .eq(UserPreference::getUserId, userId)
                .eq(UserPreference::getPreferenceKey, preferenceKey)
                .one();
    }

    /**
     * 保存指定用户的个性化配置。
     *
     * @param preference 用户个性化配置，用户标识和配置键用于定位唯一记录
     * @return 保存成功时返回 true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean savePreference(UserPreference preference) {
        UserPreference existing = lambdaQuery()
                .eq(UserPreference::getUserId, preference.getUserId())
                .eq(UserPreference::getPreferenceKey, preference.getPreferenceKey())
                .one();
        if (existing == null) {
            return save(preference);
        }
        existing.setPreferenceValue(preference.getPreferenceValue());
        existing.setRemark(preference.getRemark());
        return updateById(existing);
    }


}
