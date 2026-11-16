package com.hk.system.user.controller;

import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.file.FileTypeUtils;
import com.hk.common.core.utils.file.MimeTypeUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.file.domain.FileInfo;
import com.hk.common.file.enums.FileStorageEnum;
import com.hk.common.file.utils.FileUploadUtils;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.auth.service.TokenService;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.user.domain.dto.UserDTO;
import com.hk.system.api.model.LoginUser;
import com.hk.system.user.convert.UserConvert;
import com.hk.system.user.domain.User;
import com.hk.system.user.domain.vo.ProfileVO;
import com.hk.system.user.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

/**
 * 个人信息业务处理
 *
 * @author hk
 */
@RestController
@RequestMapping("/user/profile")
public class ProfileController extends BaseController {
    @Resource
    private IUserService userService;

    @Resource
    private UserConvert userConvert;

    @Resource
    private TokenService tokenService;

    /**
     * 个人信息
     */
    @GetMapping("/profile")
    public AjaxResult<?> profile() {
        String username = SecurityUtils.getUsername();
        User user = userService.selectUserByUserName(username);
        AjaxResult<?> ajax = AjaxResult.success(ProfileVO.from(userConvert.toVo(user)));
        ajax.put("roleGroup", userService.selectUserRoleGroup(username));
        ajax.put("postGroup", userService.selectUserPostGroup(username));
        return ajax;
    }

    /**
     * 修改用户
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping("/updateProfile")
    public AjaxResult<?> updateProfile(@RequestBody UserDTO request) {
        User user = userConvert.toEntity(request);
        LoginUser loginUser = SecurityUtils.getLoginUser(LoginUser.class);
        User currentUser = userConvert.toEntityFromVo(loginUser.getSysUser());
        currentUser.setNickName(user.getNickName());
        currentUser.setEmail(user.getEmail());
        currentUser.setPhonenumber(user.getPhonenumber());
        currentUser.setSex(user.getSex());
        User original = currentUser.getId() == null ? null
                : userService.getById(currentUser.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (StringUtils.isNotEmpty(user.getPhonenumber()) && !Objects.equals(original.getPhonenumber(), currentUser.getPhonenumber())
                && !userService.checkPhoneUnique(currentUser.getPhonenumber())) {
            return error("修改用户'" + loginUser.getUsername() + "'失败，手机号已存在");
        }
        if (StringUtils.isNotEmpty(user.getEmail()) && !Objects.equals(original.getEmail(), currentUser.getEmail())
                && !userService.checkEmailUnique(currentUser.getEmail())) {
            return error("修改用户'" + loginUser.getUsername() + "'失败，邮箱账号已存在");
        }
        if (userService.updateUserProfile(currentUser)) {
            // 更新缓存用户信息
            loginUser.setSysUser(userConvert.toVo(currentUser));
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("修改个人信息异常，请联系管理员");
    }

    /**
     * 重置密码
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping("/updatePwd")
    public AjaxResult<?> updatePwd(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        LoginUser loginUser = SecurityUtils.getLoginUser(LoginUser.class);
        Long userId = loginUser.getUserid();
        String password = loginUser.getSysUser().getPassword();
        if (!SecurityUtils.matchesPassword(oldPassword, password)) {
            return error("修改密码失败，旧密码错误");
        }
        if (SecurityUtils.matchesPassword(newPassword, password)) {
            return error("新密码不能与旧密码相同");
        }
        newPassword = SecurityUtils.encryptPassword(newPassword);
        if (userService.resetUserPwd(userId, newPassword) > 0) {
            // 更新缓存用户密码和密码最后修改时间
            User currentUser = userConvert.toEntityFromVo(loginUser.getSysUser());
            currentUser.setPwdUpdateDate(DateUtils.getNowDate());
            currentUser.setPassword(newPassword);
            loginUser.setSysUser(userConvert.toVo(currentUser));
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("修改密码异常，请联系管理员");
    }

    /**
     * 头像上传
     */
    @Log(title = "用户头像", businessType = BusinessType.UPDATE)
    @PostMapping("/avatar")
    public AjaxResult<?> avatar(@RequestParam("avatarfile") MultipartFile file) {
        if (!file.isEmpty()) {
            LoginUser loginUser = SecurityUtils.getLoginUser(LoginUser.class);
            String extension = FileTypeUtils.getExtension(file);
            if (!StringUtils.equalsAnyIgnoreCase(extension, MimeTypeUtils.IMAGE_EXTENSION)) {
                return error("文件格式不正确，请上传" + Arrays.toString(MimeTypeUtils.IMAGE_EXTENSION) + "格式");
            }
            FileInfo fileInfo = FileUploadUtils.upload(file, FileStorageEnum.AVATAR);
            if (StringUtils.isNull(fileInfo)) {
                return error("文件服务异常，请联系管理员");
            }
            String url = fileInfo.getUrl();
            if (userService.updateUserAvatar(loginUser.getUserid(), url)) {
                String oldAvatarUrl = loginUser.getSysUser().getAvatar();
                if (StringUtils.isNotEmpty(oldAvatarUrl)) {
                    FileUploadUtils.delete(oldAvatarUrl);
                }
                AjaxResult<?> ajax = AjaxResult.success();
                ajax.put("imgUrl", url);
                // 更新缓存用户头像
                loginUser.getSysUser().setAvatar(url);
                tokenService.setLoginUser(loginUser);
                return ajax;
            }
        }
        return error("上传图片异常，请联系管理员");
    }
}
