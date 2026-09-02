package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.domain.Config;
import com.hk.system.service.IConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConfigExcelService extends AbstractExcelService<Config, IConfigService> {

    /**
     * 参数配置服务。
     */
    @Resource
    private IConfigService configService;

    @Override
    protected IConfigService getService() {
        return configService;
    }

    public String getBusinessType() {
        return "config";
    }

    /**
     * 获取参数配置工作表名称。
     *
     * @return 参数配置工作表名称
     */
    @Override
    public String getSheetName() {
        return "参数配置";
    }

    public Class<Config> getEntityClass() {
        return Config.class;
    }

    public List<Config> selectExportData(Config query) {
        return getService().selectConfigList(query);
    }

}
