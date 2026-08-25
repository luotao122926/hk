package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.Role;
import com.hk.system.service.IRoleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleExcelService extends AbstractExcelService<Role, IRoleService> {

    /**
     * 角色服务。
     */
    @Resource
    private IRoleService roleService;

    @Override
    protected IRoleService getService() {
        return roleService;
    }

    public String getBusinessType() {
        return "role";
    }

    public Class<Role> getEntityClass() {
        return Role.class;
    }

    public List<Role> selectExportData(Role query) {
        return getService().selectRoleList(query);
    }

}
