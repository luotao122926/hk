package com.hk.system.controller;

import java.util.Arrays;
import java.util.Map;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.hk.common.core.domain.R;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.file.FileTypeUtils;
import com.hk.common.core.utils.file.MimeTypeUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.service.TokenService;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.RemoteFileService;
import com.hk.system.api.domain.SysFile;
import com.hk.system.api.domain.SysUser;
import com.hk.system.api.model.LoginUser;
import com.hk.system.service.ISysUserService;

/**
 * 涓汉淇℃伅 涓氬姟澶勭悊
 *
 * @author hk
 */
@RestController
@RequestMapping("/user/profile")
public class SysProfileController extends BaseController {
    @Resource
    private ISysUserService userService;

    @Resource
    private TokenService tokenService;

    @Resource
    private RemoteFileService remoteFileService;

    /**
     * 涓汉淇℃伅
     */
    @GetMapping
    public AjaxResult profile() {
        String username = SecurityUtils.getUsername();
        SysUser user = userService.selectUserByUserName(username);
        AjaxResult ajax = AjaxResult.success(user);
        ajax.put("roleGroup", userService.selectUserRoleGroup(username));
        ajax.put("postGroup", userService.selectUserPostGroup(username));
        return ajax;
    }

    /**
     * 淇敼鐢ㄦ埛
     */
    @Log(title = "涓汉淇℃伅", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult updateProfile(@RequestBody SysUser user) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser currentUser = loginUser.getSysUser();
        currentUser.setNickName(user.getNickName());
        currentUser.setEmail(user.getEmail());
        currentUser.setPhonenumber(user.getPhonenumber());
        currentUser.setSex(user.getSex());
        if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(currentUser)) {
            return error("淇敼鐢ㄦ埛'" + loginUser.getUsername() + "'澶辫触锛屾墜鏈哄彿鐮佸凡瀛樺湪");
        }
        if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(currentUser)) {
            return error("淇敼鐢ㄦ埛'" + loginUser.getUsername() + "'澶辫触锛岄偖绠辫处鍙峰凡瀛樺湪");
        }
        if (userService.updateUserProfile(currentUser)) {
            // 鏇存柊缂撳瓨鐢ㄦ埛淇℃伅
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("淇敼涓汉淇℃伅寮傚父锛岃鑱旂郴绠＄悊鍛?);
    }

    /**
     * 閲嶇疆瀵嗙爜
     */
    @Log(title = "涓汉淇℃伅", businessType = BusinessType.UPDATE)
    @PutMapping("/updatePwd")
    public AjaxResult updatePwd(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Long userId = loginUser.getUserid();
        String password = loginUser.getSysUser().getPassword();
        if (!SecurityUtils.matchesPassword(oldPassword, password)) {
            return error("淇敼瀵嗙爜澶辫触锛屾棫瀵嗙爜閿欒");
        }
        if (SecurityUtils.matchesPassword(newPassword, password)) {
            return error("鏂板瘑鐮佷笉鑳戒笌鏃у瘑鐮佺浉鍚?);
        }
        newPassword = SecurityUtils.encryptPassword(newPassword);
        if (userService.resetUserPwd(userId, newPassword) > 0) {
            // 鏇存柊缂撳瓨鐢ㄦ埛瀵嗙爜&瀵嗙爜鏈€鍚庢洿鏂版椂闂?
            loginUser.getSysUser().setPwdUpdateDate(DateUtils.getNowDate());
            loginUser.getSysUser().setPassword(newPassword);
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("淇敼瀵嗙爜寮傚父锛岃鑱旂郴绠＄悊鍛?);
    }

    /**
     * 澶村儚涓婁紶
     */
    @Log(title = "鐢ㄦ埛澶村儚", businessType = BusinessType.UPDATE)
    @PostMapping("/avatar")
    public AjaxResult avatar(@RequestParam("avatarfile") MultipartFile file) {
        if (!file.isEmpty()) {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            String extension = FileTypeUtils.getExtension(file);
            if (!StringUtils.equalsAnyIgnoreCase(extension, MimeTypeUtils.IMAGE_EXTENSION)) {
                return error("鏂囦欢鏍煎紡涓嶆纭紝璇蜂笂浼? + Arrays.toString(MimeTypeUtils.IMAGE_EXTENSION) + "鏍煎紡");
            }
            R<SysFile> fileResult = remoteFileService.upload(file);
            if (StringUtils.isNull(fileResult) || StringUtils.isNull(fileResult.getData())) {
                return error("鏂囦欢鏈嶅姟寮傚父锛岃鑱旂郴绠＄悊鍛?);
            }
            String url = fileResult.getData().getUrl();
            if (userService.updateUserAvatar(loginUser.getUserid(), url)) {
                String oldAvatarUrl = loginUser.getSysUser().getAvatar();
                if (StringUtils.isNotEmpty(oldAvatarUrl)) {
                    remoteFileService.delete(oldAvatarUrl);
                }
                AjaxResult ajax = AjaxResult.success();
                ajax.put("imgUrl", url);
                // 鏇存柊缂撳瓨鐢ㄦ埛澶村儚
                loginUser.getSysUser().setAvatar(url);
                tokenService.setLoginUser(loginUser);
                return ajax;
            }
        }
        return error("涓婁紶鍥剧墖寮傚父锛岃鑱旂郴绠＄悊鍛?);
    }
}
