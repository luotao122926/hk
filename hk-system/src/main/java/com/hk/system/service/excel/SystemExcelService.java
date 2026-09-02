package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.domain.System;
import com.hk.system.service.ISystemService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SystemExcelService extends AbstractExcelService<System, ISystemService> {

    /**
     * 系统服务。
     */
    @Resource
    private ISystemService systemService;

    @Override
    protected ISystemService getService() {
        return systemService;
    }

    public String getBusinessType() {
        return "system";
    }

    /**
     * 获取系统数据工作表名称。
     *
     * @return 系统数据工作表名称
     */
    @Override
    public String getSheetName() {
        return "系统数据";
    }

    public Class<System> getEntityClass() {
        return System.class;
    }

    public List<System> selectExportData(System query) {
        return getService().selectSystemList(query);
    }

}
