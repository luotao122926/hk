package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.DictData;
import com.hk.system.service.IDictDataService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DictDataExcelService extends AbstractExcelService<DictData, IDictDataService> {

    public String getBusinessType() {
        return "dictData";
    }

    public Class<DictData> getEntityClass() {
        return DictData.class;
    }

    public List<DictData> selectExportData(DictData query) {
        return service.selectDictDataList(query);
    }

}
