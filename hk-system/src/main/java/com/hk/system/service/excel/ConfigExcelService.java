package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.domain.Config;
import com.hk.system.service.IConfigService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConfigExcelService extends AbstractExcelService<Config, IConfigService> {

    public String getBusinessType() {
        return "config";
    }

    public Class<Config> getEntityClass() {
        return Config.class;
    }

    public List<Config> selectExportData(Config query) {
        return service.selectConfigList(query);
    }

}
