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
