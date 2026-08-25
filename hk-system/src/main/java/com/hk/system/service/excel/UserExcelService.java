package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.User;
import com.hk.system.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserExcelService extends AbstractExcelService<User, IUserService> {

    /**
     * 用户服务。
     */
    @Resource
    private IUserService userService;

    @Override
    protected IUserService getService() {
        return userService;
    }

    public String getBusinessType() {
        return "user";
    }

    public Class<User> getEntityClass() {
        return User.class;
    }

    public List<User> selectExportData(User query) {
        return getService().selectUserList(query);
    }

}
