package com.hk.job.admin.mapper;

import com.hk.common.core.utils.CollectionUtils;
import com.hk.common.core.utils.DateUtils;
import com.hk.job.admin.constant.TriggerStatus;
import com.hk.job.admin.domain.JobInfo;
import com.hk.job.admin.domain.dto.JobInfoDTO;
import com.hk.job.admin.domain.vo.JobInfoVO;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.admin.scheduler.misfire.MisfireStrategyEnum;
import com.hk.job.admin.scheduler.type.ScheduleTypeEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class JobInfoMapperTest {
    private static Logger logger = LoggerFactory.getLogger(JobInfoMapperTest.class);

    @Resource
    private JobInfoMapper jobInfoMapper;

    @Test
    public void pageList() {
        JobInfoDTO query = new JobInfoDTO();
        query.setOffset(0);
        query.setPagesize(20);
        query.setJobGroup(0);
        query.setTriggerStatus(-1);
        List<JobInfoVO> list = jobInfoMapper.pageList(query);
        int list_count = jobInfoMapper.pageListCount(query);

        logger.info("", list);
        logger.info("", list_count);

        List<JobInfo> list2 = jobInfoMapper.getJobsByGroup(1);
    }

    @Test
    public void save_load() {
        JobInfo info = new JobInfo();
        info.setJobGroup(1);
        info.setName("desc");
        info.setAuthor("setAuthor");
        info.setAlarmEmail("setAlarmEmail");
        info.setScheduleType(ScheduleTypeEnum.FIX_RATE.name());
        info.setScheduleConf(String.valueOf(33));
        info.setMisfireStrategy(MisfireStrategyEnum.DO_NOTHING.name());
        info.setExecutorRouteStrategy("setExecutorRouteStrategy");
        info.setExecutorHandler("setExecutorHandler");
        info.setExecutorParam("setExecutorParam");
        info.setExecutorBlockStrategy("setExecutorBlockStrategy");
        info.setGlueType("setGlueType");
        info.setGlueSource("setGlueSource");
        info.setGlueRemark("setGlueRemark");
        info.setChildJobId("1");

        info.setAddTime(new Date());
        info.setUpdateTime(new Date());
        info.setGlueUpdatetime(new Date());

        int count = jobInfoMapper.save(info);

        JobInfo info2 = jobInfoMapper.loadById(info.getId());
        info.setScheduleType(ScheduleTypeEnum.FIX_RATE.name());
        info.setScheduleConf(String.valueOf(44));
        info.setMisfireStrategy(MisfireStrategyEnum.FIRE_ONCE_NOW.name());
        info2.setName("desc2");
        info2.setAuthor("setAuthor2");
        info2.setAlarmEmail("setAlarmEmail2");
        info2.setExecutorRouteStrategy("setExecutorRouteStrategy2");
        info2.setExecutorHandler("setExecutorHandler2");
        info2.setExecutorParam("setExecutorParam2");
        info2.setExecutorBlockStrategy("setExecutorBlockStrategy2");
        info2.setGlueType("setGlueType2");
        info2.setGlueSource("setGlueSource2");
        info2.setGlueRemark("setGlueRemark2");
        info2.setGlueUpdatetime(new Date());
        info2.setChildJobId("1");

        info2.setUpdateTime(new Date());
        int item2 = jobInfoMapper.update(info2);

        jobInfoMapper.delete(info2.getId());

        List<JobInfo> list2 = jobInfoMapper.getJobsByGroup(1);

        int ret3 = jobInfoMapper.findAllCount();

    }

    @Test
    public void scheduleBatchUpdateTest() {

        JobInfoDTO query = new JobInfoDTO();
        query.setOffset(0);
        query.setPagesize(20);
        query.setJobGroup(0);
        query.setTriggerStatus(-1);
        List<JobInfo> list1 = jobInfoMapper.pageList(query).stream().map(item -> jobInfoMapper.loadById(item.getId())).toList();
        int batchSize = 5;

        // update
        List<JobInfo> list2 = list1.stream().filter(item -> (item.getId() >= 4 && item.getId() <= 14)).toList();
        list2.forEach(item -> {
            item.setTriggerLastTime(DateUtils.addHours(new Date(), -1).getTime());
            item.setTriggerNextTime(DateUtils.addHours(new Date(), 1).getTime());
            if (item.getId() == 5) {
                item.setTriggerStatus(TriggerStatus.STOPPED.getValue());
            }
        });

        // batch update
        List<List<JobInfo>> scheduleListBatches = CollectionUtils.split(list2, batchSize);
        for (List<JobInfo> scheduleListBatch : scheduleListBatches) {
            int totalAffected = JobAdminBootstrap.getInstance().getJobInfoMapper().scheduleBatchUpdate(scheduleListBatch);
            logger.info("scheduleBatchUpdate records:" + totalAffected);
        }
    }

}
