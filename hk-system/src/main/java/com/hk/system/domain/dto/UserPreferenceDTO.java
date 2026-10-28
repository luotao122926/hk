package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户个性化配置请求对象。
 *
 * @author hk
 * @date 2026-09-07 00:00:00
 */
@Getter
@Setter
public class UserPreferenceDTO extends BaseDTO {

    /**
     * 配置标识。
     */
    private Long preferenceId;

    /**
     * 配置键。
     */
    @NotBlank(message = "配置键不能为空")
    @Size(max = 64, message = "配置键长度不能超过64个字符")
    private String preferenceKey;

    /**
     * 配置值。
     */
    @NotBlank(message = "配置值不能为空")
    @Size(max = 65535, message = "配置值长度不能超过65535个字符")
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
