package com.hk.mps.outsourcing.mapper;

import com.hk.mps.outsourcing.domain.OutsourcingQuota;
import com.hk.mps.outsourcing.domain.dto.OutsourcingQuotaDTO;
import com.hk.mps.outsourcing.domain.vo.OutsourcingQuotaVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import java.util.List;

/**
 * 外协限额主数据访问接口。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
public interface OutsourcingQuotaMapper extends BatchMapper<OutsourcingQuota> {

    /**
     * 按条件查询外协限额。
     *
     * @param query 查询条件
     * @return 外协限额响应列表
     */
    List<OutsourcingQuotaVO> selectOutsourcingQuotaList(OutsourcingQuotaDTO query);

    /**
     * 按公司编码精确查找外协限额。
     *
     * @param companyCode 公司编码
     * @return 匹配外协限额，不存在时为空
     */
    OutsourcingQuotaVO selectByCompanyCode(String companyCode);
}
