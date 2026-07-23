package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.domain.SysPage;
import com.hk.system.service.ISysPageService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysPageExcelService extends AbstractExcelService<SysPage, ISysPageService> {

    public String getBusinessType() {
        return "page";
    }

    public Class<SysPage> getEntityClass() {
        return SysPage.class;
    }

    public List<SysPage> selectExportData(SysPage query) {
        return service.selectPageList(query);
    }

}
