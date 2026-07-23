package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.SysRole;
import com.hk.system.service.ISysRoleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysRoleExcelService extends AbstractExcelService<SysRole, ISysRoleService> {

    public String getBusinessType() {
        return "role";
    }

    public Class<SysRole> getEntityClass() {
        return SysRole.class;
    }

    public List<SysRole> selectExportData(SysRole query) {
        return service.selectRoleList(query);
    }

}
