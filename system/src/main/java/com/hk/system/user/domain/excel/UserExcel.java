package com.hk.system.user.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.SensitiveExcelConverter;
import com.hk.system.api.user.enums.UserSex;
import com.hk.system.api.user.enums.UserType;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 用户导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:10:00
 */
@Getter
@Setter
public class UserExcel {

    /**
     * 用户名。
     */
    @Excel(name = "用户名", sort = 3)
    private String userName;

    /**
     * 用户类型。
     */
    @Excel(name = "用户类型", converter = EnumExcelConverter.class,
            enumClass = UserType.class, sort = 4)
    private String userType;

    /**
     * 昵称。
     */
    @Excel(name = "昵称", sort = 5)
    private String nickName;

    /**
     * 邮箱。
     */
    @Excel(name = "邮箱", sort = 6)
    private String email;

    /**
     * 手机号码。
     */
    @Excel(name = "手机号码", converter = SensitiveExcelConverter.class,
            args = {"PHONE"}, sort = 7)
    private String phonenumber;

    /**
     * 性别。
     */
    @Excel(name = "性别", converter = EnumExcelConverter.class,
            enumClass = UserSex.class, sort = 8)
    private String sex;

    /**
     * 头像地址。
     */
    @Excel(name = "头像地址", sort = 9)
    private String avatar;

    /**
     * 密码。
     */
    @Excel(name = "密码", sort = 10)
    private String password;

    /**
     * 状态。
     */
    @Excel(name = "状态", converter = EnumExcelConverter.class,
            enumClass = CommonStatus.class, sort = 11)
    private String status;

    /**
     * 删除标志。
     */
    @Excel(name = "删除标志", sort = 12)
    private String delFlag;

    /**
     * 最后登录地址。
     */
    @Excel(name = "最后登录地址", sort = 13)
    private String loginIp;

    /**
     * 最后登录时间。
     */
    @Excel(name = "最后登录时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 14)
    private Date loginDate;

    /**
     * 密码更新时间。
     */
    @Excel(name = "密码更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 15)
    private Date pwdUpdateDate;

    /**
     * 部门名称快照。
     */
    @Excel(name = "部门名称")
    private String deptName;

}


