package com.hk.job.admin.mapper;

import com.hk.common.core.utils.DateUtils;
import com.hk.job.admin.domain.JobLogReport;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class JobLogReportMapperTest {
    private static final Logger logger = LoggerFactory.getLogger(JobLogMapperTest.class);

    @Resource
    private JobLogReportMapper jobLogReportMapper;

    @Test
    public void test() {

        Date date = DateUtils.parseDate("2025-10-01");

        JobLogReport jobLogReport = new JobLogReport();
        jobLogReport.setTriggerDay(date);
        jobLogReport.setRunningCount(444);
        jobLogReport.setSucCount(555);
        jobLogReport.setFailCount(666);
        jobLogReport.setUpdateTime(new Date());

        int ret = jobLogReportMapper.saveOrUpdate(jobLogReport);
        logger.info("ret:{}", ret);
    }
}
