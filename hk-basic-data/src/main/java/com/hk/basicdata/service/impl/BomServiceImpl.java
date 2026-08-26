package com.hk.basicdata.service.impl;

import com.hk.basicdata.domain.Bom;
import com.hk.basicdata.mapper.BomMapper;
import com.hk.basicdata.service.IBomService;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 标准BOM数据服务实现。
 *
 * @author hk
 * @date 2026-08-26 16:00:00
 */
@Service
public class BomServiceImpl extends BatchServiceImpl<BomMapper, Bom> implements IBomService {

    /**
     * 标准BOM数据访问接口。
     */
    @Resource
    private BomMapper bomMapper;

    /**
     * 根据条件查询标准BOM数据列表。
     *
     * @param bom 查询条件
     * @return 标准BOM数据列表
     */
    @Override
    public List<Bom> selectBomList(Bom bom) {
        return bomMapper.selectBomList(bom);
    }

    /**
     * 校验父件、物料和版本组合是否唯一。
     *
     * @param bom 标准BOM数据
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkBusinessKeyUnique(Bom bom) {
        Long currentId = StringUtils.isNull(bom.getId()) ? -1L : bom.getId();
        Bom existing = bomMapper.selectByBusinessKey(
                bom.getParentMaterialCode(), bom.getMaterialCode(), bom.getVersion());
        return StringUtils.isNull(existing) || existing.getId().longValue() == currentId.longValue();
    }

    /**
     * 批量删除标准BOM数据。
     *
     * @param ids BOM标识数组
     * @return 删除的数据量
     */
    @Override
    public int deleteBomByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
