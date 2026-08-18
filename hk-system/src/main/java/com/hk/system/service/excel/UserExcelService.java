package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.User;
import com.hk.system.service.IUserService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserExcelService extends AbstractExcelService<User, IUserService> {

    public String getBusinessType() {
        return "user";
    }

    public Class<User> getEntityClass() {
        return User.class;
    }

    public List<User> selectExportData(User query) {
        return service.selectUserList(query);
    }

}
