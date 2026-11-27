package com.hk.system.user.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.user.convert.UserConvert;
import com.hk.system.user.domain.User;
import com.hk.system.user.domain.excel.UserExcel;
import com.hk.system.user.service.IUserService;
import jakarta.annotation.PostConstruct;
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

    @Resource
    private IUserService userService;

    @Resource
    private UserConvert userConvert;

    /**
     * 依赖注入完成后注册用户数据导入导出策略。
     */
    @PostConstruct
    protected void initializeBusiness() {
        initialize("user", "用户数据");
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
