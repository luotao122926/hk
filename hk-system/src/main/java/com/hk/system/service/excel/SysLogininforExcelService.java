package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.SysLogininfor;
import com.hk.system.service.ISysLogininforService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysLogininforExcelService extends AbstractExcelService<SysLogininfor, ISysLogininforService> {

    public String getBusinessType() {
        return "logininfor";
    }

    public Class<SysLogininfor> getEntityClass() {
        return SysLogininfor.class;
    }

    public List<SysLogininfor> selectExportData(SysLogininfor query) {
        return service.selectLogininforList(query);
    }

}
