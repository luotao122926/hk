package com.hk.basicdata.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.material.domain.ItemSubstitute;
import com.hk.basicdata.material.domain.dto.ItemSubstituteDTO;
import com.hk.basicdata.material.domain.vo.ItemSubstituteVO;

import java.util.List;

/**
 * 物料替代料关系服务。
 *
 * @author hk
 * @date 2026-08-18 17:18:38
 */
public interface IItemSubstituteService extends IService<ItemSubstitute> {

    /**
     * 根据条件查询物料替代料关系列表。
     *
     * @param query 查询条件
     * @return 物料替代料关系列表
     */
    List<ItemSubstituteVO> selectItemSubstituteList(ItemSubstituteDTO query);

    /**
     * 仅根据主物料代码、替代物料代码校验唯一性，不排除当前记录。
     *
     * @param primaryItemCode    物料标识
     * @param substituteItemCode 替代料标识
     * @return 未存在相同唯一字段组合时返回 true
     */
    boolean checkRelationUnique(String primaryItemCode, String substituteItemCode);

    /**
     * 校验并补全原物料与替代料信息。
     *
     * @param itemSubstitute 替代关系
     */
    void normalizeItems(ItemSubstitute itemSubstitute);

    /**
     * 批量删除物料替代料关系。
     *
     * @param ids 替代关系标识数组
     * @return 删除的数据量
     */
    int deleteItemSubstituteByIds(Long[] ids);
}
