package com.hk.job.admin.mapper;

import com.hk.job.admin.domain.dto.JobRegistryDTO;
import com.hk.job.admin.domain.vo.JobRegistryVO;
import com.hk.job.core.constant.RegistTypeEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class JobRegistryMapperTest {

    @Resource
    private JobRegistryMapper jobRegistryMapper;

    @Test
    public void test() {
        int ret = jobRegistryMapper.registrySaveOrUpdate(RegistTypeEnum.EXECUTOR.name(), "hk-job-executor-z1", "v1", new Date());

        JobRegistryDTO query = new JobRegistryDTO();
        query.setTimeout(1);
        query.setNowTime(new Date());
        List<JobRegistryVO> list = jobRegistryMapper.findAll(query);

        int ret2 = jobRegistryMapper.removeDead(Arrays.asList(1));
    }

    @Test
    public void test2() throws InterruptedException {
        for (int i = 0; i < 100; i++) {
            new Thread(() -> {
                int ret = jobRegistryMapper.registrySaveOrUpdate("g1", "k1", "v1", new Date());
                System.out.println(ret);
            }).start();
        }

        TimeUnit.SECONDS.sleep(10);
    }

}
