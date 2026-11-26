package com.hk.mps.process.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.mps.process.domain.ProcessSegment;
import com.hk.mps.process.domain.dto.ProcessSegmentDTO;
import com.hk.mps.process.domain.vo.ProcessSegmentVO;
import java.util.List;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.api.domain.vo.OrganizationApiVO;

/**
 * 工艺段主数据业务接口。
 *
 * @author hk
 * @date 2026-11-25 17:18:00
 */
public interface IProcessSegmentService extends IService<ProcessSegment> {

    /**
     * 按页面数据权限查询工艺段。
     *
     * @param query 查询条件
     * @return 工艺段响应列表
     */
    List<ProcessSegmentVO> selectProcessSegmentList(ProcessSegmentDTO query);

    /**
     * 校验字段和编码唯一性后新增工艺段。
     *
     * @param dto 工艺段数据
     * @return 是否新增成功
     * @throws ServiceException 组织不存在、编码重复或字段不合法时抛出
     */
    boolean insertProcessSegment(ProcessSegmentDTO dto);

    /**
     * 校验记录和编码唯一性后修改工艺段。
     *
     * @param dto 工艺段数据
     * @return 是否修改成功
     * @throws ServiceException 记录不存在、组织不存在、编码冲突或字段不合法时抛出
     */
    boolean updateProcessSegment(ProcessSegmentDTO dto);

    /**
     * 分批读取组织对应的生产组织快照。
     *
     * @param orgCodes 组织编码集合
     * @return 可用的组织编码及名称
     * @throws ServiceException 生产组织远程查询失败时抛出
     */
    List<OrganizationApiVO> selectOrganizationSnapshots(List<String> orgCodes);
}
