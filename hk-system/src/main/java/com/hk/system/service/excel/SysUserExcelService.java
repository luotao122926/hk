package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.SysUser;
import com.hk.system.service.ISysUserService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysUserExcelService extends AbstractExcelService<SysUser, ISysUserService> {

    public String getBusinessType() {
        return "user";
    }

    public Class<SysUser> getEntityClass() {
        return SysUser.class;
    }

    public List<SysUser> selectExportData(SysUser query) {
        return service.selectUserList(query);
    }

}
