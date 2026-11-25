package com.hk.mps.outsourcing.convert;

import com.hk.mps.outsourcing.domain.OutsourcingQuota;
import com.hk.mps.outsourcing.domain.dto.OutsourcingQuotaDTO;
import com.hk.mps.outsourcing.domain.vo.OutsourcingQuotaVO;
import com.hk.mps.outsourcing.domain.excel.OutsourcingQuotaExcel;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;

/**
 * 外协限额请求、响应和导入导出模型转换。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface OutsourcingQuotaConvert extends BaseConvert<OutsourcingQuota, OutsourcingQuotaDTO, OutsourcingQuotaVO> {

    /**
     * 将导入行转换为持久化实体。
     *
     * @param source 导入行
     * @return 外协限额实体
     */
    OutsourcingQuota fromExcel(OutsourcingQuotaExcel source);

    /**
     * 将持久化实体转换为导出行。
     *
     * @param source 外协限额实体
     * @return 导出行
     */
    OutsourcingQuotaExcel toExcel(OutsourcingQuota source);
}
