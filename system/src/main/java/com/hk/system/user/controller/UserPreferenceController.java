package com.hk.system.user.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.user.convert.UserPreferenceConvert;
import com.hk.system.user.domain.UserPreference;
import com.hk.system.user.domain.dto.UserPreferenceDTO;
import com.hk.system.user.domain.dto.WorkspaceThemePreferenceDTO;
import com.hk.system.user.domain.vo.UserPreferenceVO;
import com.hk.system.user.service.IUserPreferenceService;
import com.hk.system.user.service.support.WorkspaceThemePreferenceCodec;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 当前用户个性化配置接口。
 *
 * @author hk
 * @date 2026-09-07 00:00:00
 */
@RestController
@RequestMapping("/preference")
public class UserPreferenceController extends BaseController {

    /**
     * 工作台主题配置键。
     */
    private static final String WORKSPACE_THEME_KEY = "workspace.theme";

    @Resource
    private IUserPreferenceService userPreferenceService;

    @Resource
    private UserPreferenceConvert userPreferenceConvert;

    @Resource
    private WorkspaceThemePreferenceCodec workspaceThemePreferenceCodec;

    /**
     * 查询当前用户的工作台主题。
     *
     * @return 当前用户保存的完整主题配置
     */
    @GetMapping("/workspace-theme")
    public AjaxResult<?> workspaceTheme() {
        UserPreference preference = userPreferenceService.selectPreference(
                SecurityUtils.getUserId(), WORKSPACE_THEME_KEY);
        UserPreferenceVO preferenceVO = userPreferenceConvert.toVo(preference);
        String preferenceValue = preferenceVO == null ? null : preferenceVO.getPreferenceValue();
        return success(workspaceThemePreferenceCodec.decode(preferenceValue));
    }

    /**
     * 保存当前用户的工作台主题。
     *
     * @param request 主题配置请求
     * @return 操作结果
     */
    @Log(title = "工作台主题设置", businessType = BusinessType.UPDATE)
    @PutMapping("/workspace-theme")
    public AjaxResult<?> saveWorkspaceTheme(
            @Validated @RequestBody WorkspaceThemePreferenceDTO request) {
        UserPreferenceDTO preferenceDTO = new UserPreferenceDTO();
        preferenceDTO.setPreferenceKey(WORKSPACE_THEME_KEY);
        preferenceDTO.setPreferenceValue(workspaceThemePreferenceCodec.encode(request));
        UserPreference preference = userPreferenceConvert.toEntity(preferenceDTO);
        preference.setUserId(SecurityUtils.getUserId());
        return toAjax(userPreferenceService.savePreference(preference));
    }
}
