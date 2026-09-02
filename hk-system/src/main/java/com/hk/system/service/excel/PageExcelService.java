package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.domain.Page;
import com.hk.system.domain.dto.PageDTO;
import com.hk.system.convert.PageConvert;
import com.hk.system.service.IPageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PageExcelService extends AbstractExcelService<Page, IPageService> {

    /**
     * 页面服务。
     */
    @Resource
    private IPageService pageService;
    /**
     * 页面对象转换器。
     */
    @Resource
    private PageConvert pageConvert;

    @Override
    protected IPageService getService() {
        return pageService;
    }

    public String getBusinessType() {
        return "page";
    }

    /**
     * 获取页面数据工作表名称。
     *
     * @return 页面数据工作表名称
     */
    @Override
    public String getSheetName() {
        return "页面数据";
    }

    public Class<Page> getEntityClass() {
        return Page.class;
    }

    public List<Page> selectExportData(PageDTO query) {
        return getService().selectPageList(query);
    }

    /**
     * 根据页面实体条件查询导出数据。
     *
     * @param query 页面实体查询条件
     * @return 页面导出数据
     */
    @Override
    public List<Page> selectExportData(Page query) {
        return getService().selectPageList(pageConvert.toDto(query));
    }

}
