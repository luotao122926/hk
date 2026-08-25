package com.hk.job.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.job.domain.SysJob;
import com.hk.job.service.ISysJobService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysJobExcelService extends AbstractExcelService<SysJob, ISysJobService> {

    /**
     * 定时任务服务。
     */
    @Resource
    private ISysJobService jobService;

    @Override
    protected ISysJobService getService() {
        return jobService;
    }

    public String getBusinessType() {
        return "job";
    }

    public Class<SysJob> getEntityClass() {
        return SysJob.class;
    }

    public List<SysJob> selectExportData(SysJob query) {
        return getService().selectJobList(query);
    }

}
