package com.hk.job.admin.mapper;

import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.domain.dto.JobGroupDTO;
import com.hk.job.admin.domain.vo.JobGroupVO;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class JobGroupMapperTest {

    @Resource
    private JobGroupMapper jobGroupMapper;

    @Test
    public void test() {
        List<JobGroup> list = jobGroupMapper.findAll();

        List<JobGroup> list2 = jobGroupMapper.findByAddressType(0);

        JobGroupDTO query = new JobGroupDTO();
        query.setOffset(0);
        query.setPagesize(10);
        List<JobGroupVO> page = jobGroupMapper.pageList(query);

        JobGroup group = new JobGroup();
        group.setAppname("setAppName");
        group.setName("setTitle");
        group.setAddressType(0);
        group.setAddressList("setAddressList");
        group.setUpdateTime(new Date());

        int ret = jobGroupMapper.save(group);

        JobGroup group2 = jobGroupMapper.load(group.getId());
        group2.setAppname("setAppName2");
        group2.setName("setTitle2");
        group2.setAddressType(2);
        group2.setAddressList("setAddressList2");
        group2.setUpdateTime(new Date());

        int ret2 = jobGroupMapper.update(group2);

        int ret3 = jobGroupMapper.remove(group.getId());
    }

}
