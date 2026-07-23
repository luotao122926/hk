package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.common.core.importer.service.ImportLogService;
import com.hk.system.domain.SysBtn;
import com.hk.system.mapper.SysBtnMapper;
import com.hk.system.service.ISysBtnService;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysBtnExcelService extends AbstractExcelService<SysBtn, ISysBtnService> {

    public String getBusinessType() {
        return "btn";
    }

    public Class<SysBtn> getEntityClass() {
        return SysBtn.class;
    }

    public List<SysBtn> selectExportData(SysBtn query) {
        return service.selectBtnList(query);
    }

}
