package com.hk.job.admin.mapper;

import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.domain.dto.JobGroupDTO;
import com.hk.job.admin.domain.vo.JobGroupVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 执行器组数据访问接口。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Mapper
public interface JobGroupMapper extends BatchMapper<JobGroup> {

    /**
     * 查询全部执行器组。
     *
     * @return 执行器组列表
     */
    List<JobGroup> findAll();

    /**
     * 根据地址类型查询执行器组。
     *
     * @param addressType 地址类型
     * @return 执行器组列表
     */
    List<JobGroup> findByAddressType(@Param("addressType") int addressType);

    /**
     * 新增执行器组。
     *
     * @param jobGroup 执行器组实体
     * @return 影响行数
     */
    int save(JobGroup jobGroup);

    /**
     * 更新执行器组。
     *
     * @param jobGroup 执行器组实体
     * @return 影响行数
     */
    int update(JobGroup jobGroup);

    /**
     * 删除执行器组。
     *
     * @param id 执行器组标识
     * @return 影响行数
     */
    int remove(@Param("id") int id);

    /**
     * 根据标识查询执行器组实体。
     *
     * @param id 执行器组标识
     * @return 执行器组实体
     */
    JobGroup load(@Param("id") int id);

    /**
     * 根据应用名称查询执行器组实体。
     *
     * @param appname 执行器应用名称
     * @return 执行器组实体
     */
    JobGroup loadByAppname(@Param("appname") String appname);

    /**
     * 分页查询执行器组视图。
     *
     * @param query 查询条件
     * @return 执行器组视图列表
     */
    List<JobGroupVO> pageList(JobGroupDTO query);

    /**
     * 统计执行器组数量。
     *
     * @param query 查询条件
     * @return 执行器组数量
     */
    int pageListCount(JobGroupDTO query);

}
