package com.hk.basicdata.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.material.domain.Bom;
import com.hk.basicdata.material.domain.dto.BomDTO;
import com.hk.basicdata.material.domain.vo.BomVO;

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
     * 仅根据父件编码、物料编码、版本号校验唯一性，不排除当前记录。
     *
     * @param parentMaterialCode 父件编码
     * @param materialCode       物料编码
     * @param version            版本号
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkBusinessKeyUnique(String parentMaterialCode, String materialCode, String version);

    /**
     * 批量删除标准BOM数据。
     *
     * @param ids BOM标识数组
     * @return 删除的数据量
     */
    int deleteBomByIds(Long[] ids);
}
