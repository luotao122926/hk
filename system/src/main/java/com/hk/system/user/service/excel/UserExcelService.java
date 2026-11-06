package com.hk.system.user.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.user.convert.UserConvert;
import com.hk.system.user.domain.User;
import com.hk.system.user.domain.excel.UserExcel;
import com.hk.system.user.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * 用户数据 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class UserExcelService extends AbstractExcelService<UserExcel, User> {

    private final IUserService userService;

    @Resource
    private UserConvert userConvert;

    /**
     * 注册用户数据导入导出业务。
     *
     * @param userService 业务持久化服务
     */
    public UserExcelService(IUserService userService) {
        super(userService, "user", "用户数据");
        this.userService = userService;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<User> selectPersistenceData(User query) {
        return userConvert.toEntityListFromVoList(userService.selectUserList(userConvert.toDto(query)));
    }

}
