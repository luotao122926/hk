package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.domain.Btn;
import com.hk.system.service.IBtnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BtnExcelService extends AbstractExcelService<Btn, IBtnService> {

    @Resource
    private IBtnService btnService;

    @Override
    protected IBtnService getService() {
        return btnService;
    }

    public String getBusinessType() {
        return "btn";
    }

    @Override
    public String getSheetName() {
        return "按钮数据";
    }

    public Class<Btn> getEntityClass() {
        return Btn.class;
    }

    public List<Btn> selectExportData(Btn query) {
        return getService().selectBtnList(query);
    }

}
