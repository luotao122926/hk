package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.Bom;
import com.hk.basicdata.domain.dto.BomDTO;
import com.hk.basicdata.domain.vo.BomVO;

import java.util.List;

/**
 * 标准BOM数据服务。
 *
 * @author hk
 * @date 2026-08-26 16:00:00
 */
public interface IBomService extends IService<Bom> {

    /**
     * 根据条件查询标准BOM数据列表。
     *
     * @param query 查询条件
     * @return 标准BOM数据列表
     */
    List<BomVO> selectBomList(BomDTO query);

    /**
     * 校验父件、物料和版本组合是否唯一。
     *
     * @param dto 标准BOM数据
     * @return 唯一时返回 true
     */
    boolean checkBusinessKeyUnique(BomDTO dto);

    /**
     * 批量删除标准BOM数据。
     *
     * @param ids BOM标识数组
     * @return 删除的数据量
     */
    int deleteBomByIds(Long[] ids);
}
