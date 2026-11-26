package com.hk.basicdata.supplier.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.basicdata.supplier.domain.Supplier;
import com.hk.basicdata.api.domain.vo.SupplierApiVO;
import com.hk.basicdata.supplier.domain.dto.SupplierDTO;
import com.hk.basicdata.supplier.domain.vo.SupplierVO;
import org.mapstruct.Mapper;
import com.hk.basicdata.supplier.domain.excel.SupplierExcel;

/**
 * 供应商模型转换器。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface SupplierConvert extends BaseConvert<Supplier, SupplierDTO, SupplierVO> {

    /**
     * 将导入行转换为供应商实体。
     *
     * @param source 导入行
     * @return 供应商实体
     */
    Supplier fromExcel(SupplierExcel source);

    /**
     * 将供应商实体转换为导出行。
     *
     * @param source 供应商实体
     * @return 导出行
     */
    SupplierExcel toExcel(Supplier source);

    /**
     * 转换跨服务厂家来源快照。
     *
     * @param source 供应商实体
     * @return 厂家及组织快照
     */
    SupplierApiVO toApiVo(Supplier source);
}
