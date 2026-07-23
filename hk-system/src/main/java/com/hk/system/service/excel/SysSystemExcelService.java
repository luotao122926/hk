package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.SysSystem;
import com.hk.system.service.ISysSystemService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysSystemExcelService extends AbstractExcelService<SysSystem, ISysSystemService> {

    public String getBusinessType() {
        return "system";
    }

    public Class<SysSystem> getEntityClass() {
        return SysSystem.class;
    }

    public List<SysSystem> selectExportData(SysSystem query) {
        return service.selectSystemList(query);
    }

}
