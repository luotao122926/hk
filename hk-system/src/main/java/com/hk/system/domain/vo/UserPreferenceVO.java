package com.hk.system.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户个性化配置响应对象。
 *
 * @author hk
 * @date 2026-09-07 00:00:00
 */
@Getter
@Setter
public class UserPreferenceVO extends BaseVO {

    /**
     * 配置标识。
     */
    private Long preferenceId;

    /**
     * 配置键。
     */
    private String preferenceKey;

    /**
     * 配置值。
     */
    private String preferenceValue;

    /**
     * 用户账号快照。
     */
    private String userName;

    /**
     * 用户名称快照。
     */
    private String nickName;

}
