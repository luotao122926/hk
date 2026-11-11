package com.hk.basicdata.calendar.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.calendar.domain.ResourceCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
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
