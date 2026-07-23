package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.domain.SysColumn;
import com.hk.system.service.ISysColumnService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysColumnExcelService extends AbstractExcelService<SysColumn, ISysColumnService> {

    public String getBusinessType() {
        return "column";
    }

    public Class<SysColumn> getEntityClass() {
        return SysColumn.class;
    }

    public List<SysColumn> selectExportData(SysColumn query) {
        return service.selectColumnList(query);
    }

}
