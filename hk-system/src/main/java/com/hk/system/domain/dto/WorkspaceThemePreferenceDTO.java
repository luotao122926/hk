package com.hk.system.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作台主题配置请求对象。
 *
 * @author hk
 * @date 2026-09-07 00:00:00
 */
@Getter
@Setter
@JsonIgnoreProperties({"status", "remark"})
public class WorkspaceThemePreferenceDTO extends BaseDTO {

    /**
     * 主题配置结构版本。
     */
    @NotNull(message = "主题配置版本不能为空")
    @Min(value = 1, message = "主题配置版本必须大于0")
    private Integer version;

    /**
     * 工作台主题标识。
     */
    @NotBlank(message = "主题标识不能为空")
    @Size(max = 64, message = "主题标识长度不能超过64个字符")
    @Pattern(regexp = "[A-Za-z][A-Za-z0-9_-]{0,63}", message = "主题标识格式不正确")
    private String themeId;

    /**
     * 工作台主题名称。
     */
    @NotBlank(message = "主题名称不能为空")
    @Size(max = 64, message = "主题名称长度不能超过64个字符")
    private String themeName;

    /**
     * 工作台主题颜色令牌。
     */
    @Valid
    @NotNull(message = "主题颜色不能为空")
    private WorkspaceThemeTokensDTO tokens;
}
