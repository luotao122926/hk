package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.domain.Page;
import com.hk.system.service.IPageService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PageExcelService extends AbstractExcelService<Page, IPageService> {

    public String getBusinessType() {
        return "page";
    }

    public Class<Page> getEntityClass() {
        return Page.class;
    }

    public List<Page> selectExportData(Page query) {
        return service.selectPageList(query);
    }

}
