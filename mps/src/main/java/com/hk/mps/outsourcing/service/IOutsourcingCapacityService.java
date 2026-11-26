package com.hk.mps.outsourcing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.mps.outsourcing.domain.OutsourcingCapacity;
import com.hk.mps.outsourcing.domain.dto.OutsourcingCapacityDTO;
import com.hk.mps.outsourcing.domain.vo.OutsourcingCapacityVO;
import java.util.List;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.api.domain.vo.SupplierApiVO;
import com.hk.basicdata.api.domain.dto.SupplierQueryApiDTO;

/**
 * 外协产能主数据业务接口。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
public interface IOutsourcingCapacityService extends IService<OutsourcingCapacity> {

    /**
     * 按页面数据权限查询外协产能。
     *
     * @param query 查询条件
     * @return 外协产能响应列表
     */
    List<OutsourcingCapacityVO> selectOutsourcingCapacityList(OutsourcingCapacityDTO query);

    /**
     * 校验字段和厂家唯一性后新增外协产能。
     *
     * @param dto 外协产能数据
     * @return 是否新增成功
     * @throws ServiceException 厂家不存在、厂家重复或字段不合法时抛出
     */
    boolean insertOutsourcingCapacity(OutsourcingCapacityDTO dto);

    /**
     * 校验记录和厂家唯一性后修改外协产能。
     *
     * @param dto 外协产能数据
     * @return 是否修改成功
     * @throws ServiceException 记录不存在、厂家不存在、厂家冲突或字段不合法时抛出
     */
    boolean updateOutsourcingCapacity(OutsourcingCapacityDTO dto);

    /**
     * 读取有限集合的厂家快照。
     *
     * @param query 厂家标识或编码集合，每批最多500项
     * @return 厂家及组织快照
     * @throws ServiceException 远程来源查询失败时抛出
     */
    List<SupplierApiVO> selectSupplierSnapshots(SupplierQueryApiDTO query);
}
