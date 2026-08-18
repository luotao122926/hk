package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.System;
import com.hk.system.service.ISystemService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SystemExcelService extends AbstractExcelService<System, ISystemService> {

    public String getBusinessType() {
        return "system";
    }

    public Class<System> getEntityClass() {
        return System.class;
    }

    public List<System> selectExportData(System query) {
        return service.selectSystemList(query);
    }

}
