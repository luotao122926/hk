package com.hk.mps.outsourcing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.mps.outsourcing.domain.OutsourcingQuota;
import com.hk.mps.outsourcing.domain.dto.OutsourcingQuotaDTO;
import com.hk.mps.outsourcing.domain.vo.OutsourcingQuotaVO;
import java.util.List;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.api.domain.vo.OrganizationApiVO;

/**
 * 外协限额主数据业务接口。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
public interface IOutsourcingQuotaService extends IService<OutsourcingQuota> {

    /**
     * 按页面数据权限查询外协限额。
     *
     * @param query 查询条件
     * @return 外协限额响应列表
     */
    List<OutsourcingQuotaVO> selectOutsourcingQuotaList(OutsourcingQuotaDTO query);

    /**
     * 校验字段和编码唯一性后新增外协限额。
     *
     * @param dto 外协限额数据
     * @return 是否新增成功
     * @throws ServiceException 公司不存在、编码重复或字段不合法时抛出
     */
    boolean insertOutsourcingQuota(OutsourcingQuotaDTO dto);

    /**
     * 校验记录和编码唯一性后修改外协限额。
     *
     * @param dto 外协限额数据
     * @return 是否修改成功
     * @throws ServiceException 记录不存在、公司不存在、编码冲突或字段不合法时抛出
     */
    boolean updateOutsourcingQuota(OutsourcingQuotaDTO dto);

    /**
     * 分批读取公司对应的生产组织快照。
     *
     * @param companyCodes 公司编码集合
     * @return 可用的组织编码及名称
     * @throws ServiceException 生产组织远程查询失败时抛出
     */
    List<OrganizationApiVO> selectCompanySnapshots(List<String> companyCodes);
}
