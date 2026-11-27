package com.hk.basicdata.material.mapper;

import com.hk.basicdata.material.domain.Bom;
import com.hk.basicdata.material.domain.dto.BomDTO;
import com.hk.basicdata.material.domain.vo.BomVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 标准BOM数据访问接口。
 *
 * @author hk
 * @date 2026-08-26 16:00:00
 */
public interface BomMapper extends BatchMapper<Bom> {

    /**
     * 根据条件查询标准BOM数据列表。
     *
     * @param query 查询条件
     * @return 标准BOM数据列表
     */
    List<BomVO> selectBomList(BomDTO query);

    /**
     * 查询直接引用指定物料的父件BOM关系，只返回一层，不分页。
     *
     * @param materialCode 精确匹配的物料编码
     * @param version      精确匹配的BOM版本，为空时查询所有版本
     * @return 直接父件关系列表
     */
    List<BomVO> selectBomParentRelations(@Param("materialCode") String materialCode,
                                         @Param("version") String version);

    /**
     * 递归查询指定物料的全部下级BOM关系，一次取回全部层级，不分页。
     *
     * @param materialCode 递归展开的根物料编码
     * @param version      精确匹配的BOM版本，为空时查询所有版本
     * @return 全部层级的下级BOM关系列表
     */
    List<BomVO> selectBomDescendantRelations(@Param("materialCode") String materialCode,
                                             @Param("version") String version);

    /**
     * 根据父件、物料和版本查询标准BOM数据。
     *
     * @param parentMaterialCode 父件编码
     * @param materialCode       物料编码
     * @param version            版本号
     * @return 标准BOM数据，不存在时返回空
     */
    BomVO selectByBusinessKey(@Param("parentMaterialCode") String parentMaterialCode,
                              @Param("materialCode") String materialCode,
                              @Param("version") String version);
}
