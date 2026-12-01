package com.hk.basicdata.material.convert;

import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.api.domain.vo.ItemSnapshotApiVO;
import com.hk.basicdata.material.domain.dto.ItemDTO;
import com.hk.basicdata.material.domain.vo.ItemVO;
import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import org.mapstruct.Mapper;
import com.hk.basicdata.material.domain.excel.ItemExcel;

/**
 * 物料主数据模型转换器。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
@Mapper(config = BaseMapperStruct.class)
public interface ItemConvert extends BaseConvert<Item, ItemDTO, ItemVO> {

    /**
     * 转换物料跨服务关联快照。
     *
     * @param source 物料实体
     * @return 物料标识、编码及名称
     */
    ItemSnapshotApiVO toSnapshot(Item source);
    /**
     * 转换导入物料。
     *
     * @param source 导入数据
     * @return 物料实体
     */
    Item fromExcel(ItemExcel source);

    /**
     * 转换导出物料。
     *
     * @param source 物料实体
     * @return 导出数据
     */
    ItemExcel toExcel(Item source);
}
