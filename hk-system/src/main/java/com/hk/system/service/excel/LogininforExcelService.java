package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.Logininfor;
import com.hk.system.service.ILogininforService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogininforExcelService extends AbstractExcelService<Logininfor, ILogininforService> {

    /**
     * 登录日志服务。
     */
    @Resource
    private ILogininforService logininforService;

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

    public List<Logininfor> selectExportData(Logininfor query) {
        return getService().selectLogininforList(query);
    }

}
