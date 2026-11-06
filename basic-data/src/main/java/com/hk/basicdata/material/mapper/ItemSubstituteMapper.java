package com.hk.basicdata.material.mapper;

import com.hk.basicdata.material.domain.ItemSubstitute;
import com.hk.basicdata.material.domain.dto.ItemSubstituteDTO;
import com.hk.basicdata.material.domain.vo.ItemSubstituteVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 物料替代关系数据访问接口。
 *
 * @author hk
 * @date 2026-08-18 17:18:38
 */
public interface ItemSubstituteMapper extends BatchMapper<ItemSubstitute> {

    /**
     * 根据查询条件查询物料替代关系列表。
     *
     * @param query 查询条件
     * @return 物料替代关系列表
     */
    List<ItemSubstituteVO> selectItemSubstituteList(ItemSubstituteDTO query);

    /**
     * 根据原物料、替代物料查询替代关系。
     *
     * @param primaryItemCode    主物料代码
     * @param substituteItemCode 替代物料代码
     * @return 替代关系，不存在时返回空
     */
    ItemSubstituteVO selectByRelation(@Param("primaryItemCode") String primaryItemCode,
                                      @Param("substituteItemCode") String substituteItemCode);
}
