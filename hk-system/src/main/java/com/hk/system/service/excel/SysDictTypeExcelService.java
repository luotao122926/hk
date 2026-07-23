package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.SysDictType;
import com.hk.system.service.ISysDictTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysDictTypeExcelService extends AbstractExcelService<SysDictType, ISysDictTypeService> {

    public String getBusinessType() {
        return "dictType";
    }

    public Class<SysDictType> getEntityClass() {
        return SysDictType.class;
    }

    public List<SysDictType> selectExportData(SysDictType query) {
        return service.selectDictTypeList(query);
    }

}
