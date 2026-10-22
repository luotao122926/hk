package com.hk.job.admin.mapper;

import com.hk.job.admin.domain.JobLog;
import com.hk.job.admin.domain.dto.JobLogDTO;
import com.hk.job.admin.domain.vo.JobLogVO;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class JobLogMapperTest {

    @Resource
    private JobLogMapper jobLogMapper;

    @Test
    public void test() {
        JobLogDTO query = new JobLogDTO();
        query.setOffset(0);
        query.setPagesize(10);
        query.setJobGroup(1);
        query.setJobId(1);
        query.setLogStatus(1);
        List<JobLogVO> list = jobLogMapper.pageList(query);
        int list_count = jobLogMapper.pageListCount(query);

        JobLog log = new JobLog();
        log.setJobGroup(1);
        log.setJobId(1);

        long ret1 = jobLogMapper.save(log);
        JobLog dto = jobLogMapper.load(log.getId());

        log.setTriggerTime(new Date());
        log.setTriggerCode(1);
        log.setTriggerMsg("1");
        log.setExecutorAddress("1");
        log.setExecutorHandler("1");
        log.setExecutorParam("1");
        ret1 = jobLogMapper.updateTriggerInfo(log);
        dto = jobLogMapper.load(log.getId());


        log.setHandleTime(new Date());
        log.setHandleCode(2);
        log.setHandleMsg("2");
        ret1 = jobLogMapper.updateHandleInfo(log);
        dto = jobLogMapper.load(log.getId());


        List<Long> ret4 = jobLogMapper.findClearLogIds(1, 1, new Date(), 100, 100);

        int ret2 = jobLogMapper.delete(log.getJobId());

    }

}
