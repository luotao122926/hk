package com.hk.job.admin.mapper;

import com.hk.job.admin.domain.JobRegistry;
import com.hk.job.admin.domain.dto.JobRegistryDTO;
import com.hk.job.admin.domain.vo.JobRegistryVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 执行器注册信息数据访问接口。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Mapper
public interface JobRegistryMapper extends BatchMapper<JobRegistry> {

    /**
     * 查询已经失效的注册信息标识。
     *
     * @param timeout 超时时间，单位为秒
     * @param nowTime 查询基准时间
     * @return 注册信息标识列表
     */
    List<Integer> findDead(@Param("timeout") int timeout,
                                  @Param("nowTime") Date nowTime);

    /**
     * 删除失效的注册信息。
     *
     * @param ids 注册信息标识列表
     * @return 影响行数
     */
    int removeDead(@Param("ids") List<Integer> ids);

    /**
     * 查询有效注册信息。
     *
     * @param query 查询条件
     * @return 注册信息视图列表
     */
    List<JobRegistryVO> findAll(JobRegistryDTO query);

    /**
     * 新增或刷新注册信息。
     *
     * @param registryGroup 注册分组
     * @param registryKey 注册键
     * @param registryValue 注册值
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int registrySaveOrUpdate(@Param("registryGroup") String registryGroup,
                            @Param("registryKey") String registryKey,
                            @Param("registryValue") String registryValue,
                            @Param("updateTime") Date updateTime);

    /**
     * 删除指定注册信息。
     *
     * @param registryGroup 注册分组
     * @param registryKey 注册键
     * @param registryValue 注册值
     * @return 影响行数
     */
    int registryDelete(@Param("registryGroup") String registryGroup,
                          @Param("registryKey") String registryKey,
                          @Param("registryValue") String registryValue);

    /**
     * 根据注册分组和注册键删除注册信息。
     *
     * @param registryGroup 注册分组
     * @param registryKey 注册键
     * @return 影响行数
     */
    int removeByRegistryGroupAndKey(@Param("registryGroup") String registryGroup,
                                           @Param("registryKey") String registryKey);

}
