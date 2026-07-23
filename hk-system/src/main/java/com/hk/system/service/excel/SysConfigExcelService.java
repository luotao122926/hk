package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.domain.SysConfig;
import com.hk.system.service.ISysConfigService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysConfigExcelService extends AbstractExcelService<SysConfig, ISysConfigService> {

    public String getBusinessType() {
        return "config";
    }

    public Class<SysConfig> getEntityClass() {
        return SysConfig.class;
    }

    public List<SysConfig> selectExportData(SysConfig query) {
        return service.selectConfigList(query);
    }

}
