package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.Logininfor;
import com.hk.system.service.ILogininforService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogininforExcelService extends AbstractExcelService<Logininfor, ILogininforService> {

    public String getBusinessType() {
        return "logininfor";
    }

    public Class<Logininfor> getEntityClass() {
        return Logininfor.class;
    }

    public List<Logininfor> selectExportData(Logininfor query) {
        return service.selectLogininforList(query);
    }

}
