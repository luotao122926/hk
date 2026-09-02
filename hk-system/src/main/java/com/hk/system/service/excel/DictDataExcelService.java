package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.domain.DictData;
import com.hk.system.service.IDictDataService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DictDataExcelService extends AbstractExcelService<DictData, IDictDataService> {

    /**
     * 字典数据服务。
     */
    @Resource
    private IDictDataService dictDataService;

    @Override
    protected IDictDataService getService() {
        return dictDataService;
    }

    public String getBusinessType() {
        return "dictData";
    }

    /**
     * 获取字典数据工作表名称。
     *
     * @return 字典数据工作表名称
     */
    @Override
    public String getSheetName() {
        return "字典数据";
    }

    public Class<DictData> getEntityClass() {
        return DictData.class;
    }

    public List<DictData> selectExportData(DictData query) {
        return getService().selectDictDataList(query);
    }

}
