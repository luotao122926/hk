package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.SysDictData;
import com.hk.system.service.ISysDictDataService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysDictDataExcelService extends AbstractExcelService<SysDictData, ISysDictDataService> {

    public String getBusinessType() {
        return "dictData";
    }

    public Class<SysDictData> getEntityClass() {
        return SysDictData.class;
    }

    public List<SysDictData> selectExportData(SysDictData query) {
        return service.selectDictDataList(query);
    }

}
