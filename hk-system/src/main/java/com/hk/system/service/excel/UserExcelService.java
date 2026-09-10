package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.api.domain.dto.UserDTO;
import com.hk.system.convert.UserConvert;
import com.hk.system.domain.User;
import com.hk.system.domain.excel.UserExcel;
import com.hk.system.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户数据 Excel 服务。
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Service
public class UserExcelService extends AbstractExcelService<User, IUserService> {

    /**
     * 用户服务。
     */
    @Resource
    private IUserService userService;

    @Resource
    private UserConvert userConvert;

    @Override
    protected IUserService getService() {
        return userService;
    }

    public String getBusinessType() {
        return "user";
    }

    /**
     * 获取用户数据工作表名称。
     *
     * @return 用户数据工作表名称
     */
    @Override
    public String getSheetName() {
        return "用户数据";
    }

    @SuppressWarnings("unchecked")
    public Class<User> getEntityClass() {
        return (Class<User>) (Class<?>) UserExcel.class;
    }

    @Override
    public List<User> selectExportData(User query) {
        return getService().selectUserList(userConvert.toDto(query));
    }

    public List<User> selectExportData(UserDTO query) {
        return getService().selectUserList(query);
    }

}
