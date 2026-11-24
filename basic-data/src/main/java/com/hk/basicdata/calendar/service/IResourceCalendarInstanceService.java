package com.hk.basicdata.calendar.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.calendar.domain.ResourceCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarRefreshTask;
import com.hk.basicdata.calendar.domain.vo.ResourceCalendarInstanceVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;


/**
 * 资源日历实例业务接口。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
public interface IResourceCalendarInstanceService extends IService<ResourceCalendarInstance> {

    /**
     * 空闲时直接全量刷新，繁忙时按顺序入队等待。
     *
     * @return 直接刷新完成返回 true，已入队返回 false
     * @throws ServiceException 入队或生成失败时抛出
     */
    boolean refreshAll();

    /**
     * 提交全量覆盖任务，业务 SQL 执行成功后直接入队，执行时读取最新计划周期。
     */
    void refreshAllAsync();

    /**
     * 按新增或修改后的规则提交增量扣减任务，整批操作只入队一次。
     *
     * @param affectedRules 受影响的异常规则快照，空集合不提交
     */
    void refreshChangesAsync(List<ExceptionCalendarDTO> affectedRules);

    /**
     * 队列消费者同步生成资源池日历，通过一次或多次批量操作落库，不创建生成事务或行锁。
     * 已完成批次独立提交，失败不会回滚已完成的批次。
     *
     * @param task 当前队列任务
     */
    void generateCalendars(ResourceCalendarRefreshTask task);

    /**
     * 查询应用页面数据权限的资源日历实例列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<ResourceCalendarInstanceVO> selectResourceCalendarInstanceList(ResourceCalendarInstanceDTO query);

    /**
     * 按业务唯一键保存资源日历实例，存在则更新，否则新增。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     * @throws ServiceException 关联或字段校验失败时抛出
     */
    boolean insertResourceCalendarInstance(ResourceCalendarInstanceDTO dto);

    /**
     * 按业务唯一键保存资源日历实例，未匹配时新增。
     *
     * @param dto 业务数据
     * @return 是否保存成功
     * @throws ServiceException 关联或字段校验失败时抛出
     */
    boolean updateResourceCalendarInstance(ResourceCalendarInstanceDTO dto);
}
