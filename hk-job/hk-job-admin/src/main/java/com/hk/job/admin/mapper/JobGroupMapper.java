package com.hk.job.admin.mapper;

import com.hk.job.admin.model.JobGroup;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created by xuxueli on 16/9/30.
 */
@Mapper
public interface JobGroupMapper extends BatchMapper<JobGroup> {

    List<JobGroup> findAll();

    List<JobGroup> findByAddressType(@Param("addressType") int addressType);

    int save(JobGroup jobGroup);

    int update(JobGroup jobGroup);

    int remove(@Param("id") int id);

    JobGroup load(@Param("id") int id);

    JobGroup loadByAppname(@Param("appname") String appname);

    List<JobGroup> pageList(@Param("offset") int offset,
                                      @Param("pagesize") int pagesize,
                                      @Param("appname") String appname,
                                      @Param("name") String name);

    int pageListCount(@Param("offset") int offset,
                             @Param("pagesize") int pagesize,
                             @Param("appname") String appname,
                             @Param("name") String name);

}
