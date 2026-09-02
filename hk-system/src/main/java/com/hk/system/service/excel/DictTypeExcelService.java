package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.domain.DictType;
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

    /**
     * 获取字典类型工作表名称。
     *
     * @return 字典类型工作表名称
     */
    @Override
    public String getSheetName() {
        return "字典类型";
    }

    public Class<DictType> getEntityClass() {
        return DictType.class;
    }

    public List<DictType> selectExportData(DictType query) {
        return getService().selectDictTypeList(query);
    }

}
