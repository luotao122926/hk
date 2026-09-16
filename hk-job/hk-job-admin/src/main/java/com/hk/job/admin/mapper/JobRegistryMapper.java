package com.hk.job.admin.mapper;

import com.hk.job.admin.model.JobRegistry;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * Created by xuxueli on 16/9/30.
 */
@Mapper
public interface JobRegistryMapper extends BatchMapper<JobRegistry> {

    List<Integer> findDead(@Param("timeout") int timeout,
                                  @Param("nowTime") Date nowTime);

    int removeDead(@Param("ids") List<Integer> ids);

    List<JobRegistry> findAll(@Param("timeout") int timeout,
                                        @Param("nowTime") Date nowTime);

    int registrySaveOrUpdate(@Param("registryGroup") String registryGroup,
                            @Param("registryKey") String registryKey,
                            @Param("registryValue") String registryValue,
                            @Param("updateTime") Date updateTime);

    int registryDelete(@Param("registryGroup") String registryGroup,
                          @Param("registryKey") String registryKey,
                          @Param("registryValue") String registryValue);

    int removeByRegistryGroupAndKey(@Param("registryGroup") String registryGroup,
                                           @Param("registryKey") String registryKey);

}
