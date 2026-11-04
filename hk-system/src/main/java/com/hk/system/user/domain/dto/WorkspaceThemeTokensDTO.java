package com.hk.system.user.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作台主题颜色令牌请求对象。
 *
 * @author hk
 * @date 2026-09-07 00:00:00
 */
@Getter
@Setter
@JsonIgnoreProperties({"status", "remark"})
public class WorkspaceThemeTokensDTO extends BaseQueryDTO {

    /**
     * 普通颜色允许的格式。
     */
    private static final String COLOR_PATTERN =
            "(?i)^(?:#[0-9a-f]{3,8}|rgba?\\([0-9.,\\s%]+\\))$";

    /**
     * 背景颜色允许的格式，兼容现有主题使用的受限渐变表达式。
     */
    private static final String BACKGROUND_PATTERN =
            "(?i)^(?!.*(?:url|var|expression)\\s*\\()(?!.*[;{}])"
                    + "(?:#[0-9a-f]{3,8}|rgba?\\([0-9.,\\s%]+\\)|"
                    + "(?:(?:linear|radial)-gradient\\([a-z0-9#.,()%\\s-]+\\))"
                    + "(?:\\s*,\\s*(?:linear|radial)-gradient\\([a-z0-9#.,()%\\s-]+\\))*)$";

    /**
     * 页面背景颜色。
     */
    @NotBlank(message = "页面背景颜色不能为空")
    @Size(max = 512, message = "页面背景颜色长度不能超过512个字符")
    @Pattern(regexp = BACKGROUND_PATTERN, message = "页面背景颜色格式不正确")
    private String pageBackground;

    /**
     * 菜单背景颜色。
     */
    @NotBlank(message = "菜单背景颜色不能为空")
    @Size(max = 512, message = "菜单背景颜色长度不能超过512个字符")
    @Pattern(regexp = BACKGROUND_PATTERN, message = "菜单背景颜色格式不正确")
    private String menuBackground;

    /**
     * 按钮背景颜色。
     */
    @NotBlank(message = "按钮背景颜色不能为空")
    @Size(max = 64, message = "按钮背景颜色长度不能超过64个字符")
    @Pattern(regexp = COLOR_PATTERN, message = "按钮背景颜色格式不正确")
    private String buttonBackground;

    /**
     * 按钮文字颜色。
     */
    @NotBlank(message = "按钮文字颜色不能为空")
    @Size(max = 64, message = "按钮文字颜色长度不能超过64个字符")
    @Pattern(regexp = COLOR_PATTERN, message = "按钮文字颜色格式不正确")
    private String buttonText;

    /**
     * 界面强调颜色。
     */
    @NotBlank(message = "界面强调颜色不能为空")
    @Size(max = 64, message = "界面强调颜色长度不能超过64个字符")
    @Pattern(regexp = COLOR_PATTERN, message = "界面强调颜色格式不正确")
    private String accent;

    /**
     * 侧边栏主要文字颜色。
     */
    @NotBlank(message = "侧边栏文字颜色不能为空")
    @Size(max = 64, message = "侧边栏文字颜色长度不能超过64个字符")
    @Pattern(regexp = COLOR_PATTERN, message = "侧边栏文字颜色格式不正确")
    private String sidebarText;

    /**
     * 侧边栏辅助文字颜色。
     */
    @NotBlank(message = "侧边栏辅助文字颜色不能为空")
    @Size(max = 64, message = "侧边栏辅助文字颜色长度不能超过64个字符")
    @Pattern(regexp = COLOR_PATTERN, message = "侧边栏辅助文字颜色格式不正确")
    private String sidebarTextSoft;

    /**
     * 侧边栏边框颜色。
     */
    @NotBlank(message = "侧边栏边框颜色不能为空")
    @Size(max = 64, message = "侧边栏边框颜色长度不能超过64个字符")
    @Pattern(regexp = COLOR_PATTERN, message = "侧边栏边框颜色格式不正确")
    private String sidebarBorder;

    /**
     * 侧边栏悬停背景颜色。
     */
    @NotBlank(message = "侧边栏悬停颜色不能为空")
    @Size(max = 64, message = "侧边栏悬停颜色长度不能超过64个字符")
    @Pattern(regexp = COLOR_PATTERN, message = "侧边栏悬停颜色格式不正确")
    private String sidebarHover;

    /**
     * 侧边栏选中背景颜色。
     */
    @NotBlank(message = "侧边栏选中颜色不能为空")
    @Size(max = 64, message = "侧边栏选中颜色长度不能超过64个字符")
    @Pattern(regexp = COLOR_PATTERN, message = "侧边栏选中颜色格式不正确")
    private String sidebarActive;
}
