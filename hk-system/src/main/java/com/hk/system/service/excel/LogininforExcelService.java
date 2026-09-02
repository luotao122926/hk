package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.domain.Logininfor;
import com.hk.system.api.domain.dto.LogininforDTO;
import com.hk.system.convert.LogininforConvert;
import com.hk.system.service.ILogininforService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 登录日志 Excel 服务。
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Service
public class LogininforExcelService extends AbstractExcelService<Logininfor, ILogininforService> {

    /**
     * 登录日志服务。
     */
    @Resource
    private ILogininforService logininforService;

    @Resource
    private LogininforConvert logininforConvert;

    @Override
    protected ILogininforService getService() {
        return logininforService;
    }

    public String getBusinessType() {
        return "logininfor";
    }

    /**
     * 获取登录日志工作表名称。
     *
     * @return 登录日志工作表名称
     */
    @Override
    public String getSheetName() {
        return "登录日志";
    }

    public Class<Logininfor> getEntityClass() {
        return Logininfor.class;
    }

    @Override
    public List<Logininfor> selectExportData(Logininfor query) {
        return getService().selectLogininforList(logininforConvert.toDto(query));
    }

    public List<Logininfor> selectExportData(LogininforDTO query) {
        return getService().selectLogininforList(query);
    }

}
