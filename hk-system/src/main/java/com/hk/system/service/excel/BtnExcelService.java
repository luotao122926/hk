package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.domain.Btn;
import com.hk.system.service.IBtnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BtnExcelService extends AbstractExcelService<Btn, IBtnService> {

    /**
     * 按钮服务。
     */
    @Resource
    private IBtnService btnService;

    @Override
    protected IBtnService getService() {
        return btnService;
    }

    public String getBusinessType() {
        return "btn";
    }

    public Class<Btn> getEntityClass() {
        return Btn.class;
    }

    public List<Btn> selectExportData(Btn query) {
        return getService().selectBtnList(query);
    }

}
