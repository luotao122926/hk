package com.hk.system.user.service.support;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.user.domain.dto.WorkspaceThemePreferenceDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

/**
 * 工作台主题配置 JSON 转换器。
 *
 * @author hk
 * @date 2026-09-07 00:00:00
 */
@Component
public class WorkspaceThemePreferenceCodec {

    private final ObjectMapper objectMapper;

    private final Validator validator;

    /**
     * 创建工作台主题配置 JSON 转换器。
     *
     * @param objectMapper 公共 JSON 对象转换器
     * @param validator    参数校验器
     */
    public WorkspaceThemePreferenceCodec(ObjectMapper objectMapper, Validator validator) {
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    /**
     * 将主题配置序列化为数据库配置值。
     *
     * @param preference 主题配置
     * @return 主题配置 JSON
     * @throws ServiceException 主题配置无法序列化时抛出
     */
    public String encode(WorkspaceThemePreferenceDTO preference) {
        validate(preference);
        try {
            return objectMapper.writeValueAsString(preference);
        } catch (JacksonException exception) {
            throw new ServiceException("工作台主题配置序列化失败");
        }
    }

    /**
     * 将数据库配置值解析为主题配置，旧的纯主题标识将转换为兼容对象。
     *
     * @param preferenceValue 数据库配置值
     * @return 主题配置，不存在时返回空
     * @throws ServiceException JSON 主题配置格式错误时抛出
     */
    public WorkspaceThemePreferenceDTO decode(String preferenceValue) {
        if (StringUtils.isBlank(preferenceValue)) {
            return null;
        }
        String normalizedValue = preferenceValue.trim();
        if (!normalizedValue.startsWith("{")) {
            WorkspaceThemePreferenceDTO legacyPreference = new WorkspaceThemePreferenceDTO();
            legacyPreference.setVersion(1);
            legacyPreference.setThemeId(normalizedValue);
            return legacyPreference;
        }
        try {
            WorkspaceThemePreferenceDTO preference =
                    objectMapper.readValue(normalizedValue, WorkspaceThemePreferenceDTO.class);
            validate(preference);
            return preference;
        } catch (JacksonException exception) {
            throw new ServiceException("工作台主题配置数据格式错误");
        }
    }

    /**
     * 校验完整主题配置及其颜色令牌。
     *
     * @param preference 主题配置
     * @throws ServiceException 主题配置不符合约束时抛出
     */
    private void validate(WorkspaceThemePreferenceDTO preference) {
        Set<ConstraintViolation<WorkspaceThemePreferenceDTO>> violations = validator.validate(preference);
        if (!violations.isEmpty()) {
            String message = violations.iterator().next().getMessage();
            throw new ServiceException("工作台主题配置无效：" + message);
        }
    }
}
