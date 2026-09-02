package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.domain.Role;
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

    /**
     * 获取角色数据工作表名称。
     *
     * @return 角色数据工作表名称
     */
    @Override
    public String getSheetName() {
        return "角色数据";
    }

    public Class<Role> getEntityClass() {
        return Role.class;
    }

    public List<Role> selectExportData(Role query) {
        return getService().selectRoleList(query);
    }

}
