package com.hk.basicdata.calendar.mapper;

import com.hk.basicdata.calendar.domain.ResourceCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.vo.ResourceCalendarInstanceVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;

import java.util.List;

/**
 * 资源日历实例数据映射接口。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
public interface ResourceCalendarInstanceMapper extends BatchMapper<ResourceCalendarInstance> {

    /**
     * 查询资源日历实例主数据列表。
     *
     * @param query 查询条件
     * @return 业务列表
     */
    List<ResourceCalendarInstanceVO> selectResourceCalendarInstanceList(ResourceCalendarInstanceDTO query);

    /**
     * 根据日期和对象类型、对象编码定位唯一记录，不受页面权限过滤影响。
     *
     * @param query 日期与对象类型、对象编码
     * @return 已有记录，不存在时为空
     */
    ResourceCalendarInstanceVO selectByCalendarKey(ResourceCalendarInstanceDTO query);
}
