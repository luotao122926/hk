package com.hk.job.admin.mapper;

import com.hk.job.admin.domain.JobLogGlue;
import com.hk.job.admin.domain.dto.JobLogGlueDTO;
import com.hk.job.admin.domain.vo.JobLogGlueVO;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class JobLogGlueMapperTest {

    @Resource
    private JobLogGlueMapper jobLogGlueMapper;

    @Test
    public void test() {
        JobLogGlue logGlue = new JobLogGlue();
        logGlue.setJobId(1);
        logGlue.setGlueType("1");
        logGlue.setGlueSource("1");
        logGlue.setGlueRemark("1");

        logGlue.setAddTime(new Date());
        logGlue.setUpdateTime(new Date());
        int ret = jobLogGlueMapper.save(logGlue);

        JobLogGlueDTO query = new JobLogGlueDTO();
        query.setJobId(1);
        List<JobLogGlueVO> list = jobLogGlueMapper.findByJobId(query);

        int ret2 = jobLogGlueMapper.removeOld(1, 1);

        int ret3 = jobLogGlueMapper.deleteByJobId(1);
    }

}
