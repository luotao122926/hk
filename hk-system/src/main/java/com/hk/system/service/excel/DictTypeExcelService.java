package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.DictType;
import com.hk.system.service.IDictTypeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DictTypeExcelService extends AbstractExcelService<DictType, IDictTypeService> {

    /**
     * 字典类型服务。
     */
    @Resource
    private IDictTypeService dictTypeService;

    @Override
    protected IDictTypeService getService() {
        return dictTypeService;
    }

    public String getBusinessType() {
        return "dictType";
    }

    public Class<DictType> getEntityClass() {
        return DictType.class;
    }

    public List<DictType> selectExportData(DictType query) {
        return getService().selectDictTypeList(query);
    }

}
