package com.hk.system.user.domain.vo;

import com.hk.system.api.organization.domain.vo.DeptVO;
import com.hk.system.api.user.domain.vo.UserVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 当前用户个人资料响应对象。
 *
 * <p>该对象只面向浏览器端个人资料页面，避免将密码、状态、登录审计和权限
 * 等内部字段序列化到客户端。</p>
 *
 * @author hk
 * @date 2026-08-06 00:00:00
 */
@Getter
@Setter
public class ProfileVO {

    /**
     * 用户标识。
     */
    private Long id;

    /**
     * 用户账号。
     */
    private String userName;

    /**
     * 用户昵称。
     */
    private String nickName;

    /**
     * 用户邮箱。
     */
    private String email;

    /**
     * 手机号码。
     */
    private String phonenumber;

    /**
     * 用户性别。
     */
    private String sex;

    /**
     * 用户头像地址。
     */
    private String avatar;

    /**
     * 所属部门。
     */
    private DeptVO dept;

    /**
     * 创建时间。
     */
    private Date createTime;

    /**
     * 将内部用户视图转换为浏览器端资料视图。
     *
     * @param user 内部用户视图
     * @return 脱敏后的个人资料
     */
    public static ProfileVO from(UserVO user) {
        ProfileVO profile = new ProfileVO();
        if (user == null) {
            return profile;
        }
        profile.setId(user.getId());
        profile.setUserName(user.getUserName());
        profile.setNickName(user.getNickName());
        profile.setEmail(user.getEmail());
        profile.setPhonenumber(user.getPhonenumber());
        profile.setSex(user.getSex());
        profile.setAvatar(user.getAvatar());
        profile.setDept(user.getDept());
        profile.setCreateTime(user.getCreateTime());
        return profile;
    }
}
