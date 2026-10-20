package com.hk.basicdata.service.impl;

import com.hk.basicdata.convert.ProductionLineConvert;
import com.hk.basicdata.domain.ProductionLine;
import com.hk.basicdata.domain.dto.ProductionLineDTO;
import com.hk.basicdata.domain.vo.ProductionLineVO;
import com.hk.basicdata.mapper.ProductionLineMapper;
import com.hk.basicdata.service.IProductionLineService;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 产线信息服务实现。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
@Service
public class ProductionLineServiceImpl extends BaseServiceImpl<ProductionLineMapper, ProductionLine, ProductionLineVO>
        implements IProductionLineService {

    @Resource
    private ProductionLineMapper productionLineMapper;

    @Resource
    private ProductionLineConvert productionLineConvert;

    /**
     * 根据条件及当前页面数据权限查询产线列表。
     *
     * @param query 查询条件
     * @return 产线信息列表
     */
    @Override
    public List<ProductionLineVO> selectProductionLineList(ProductionLineDTO query) {
        return queryWithDataPermission(ProductionLineMapper.class, "selectProductionLineList",
                () -> productionLineMapper.selectProductionLineList(query));
    }

    /**
     * 校验产线编码是否唯一。
     *
     * @param productionLine 产线信息
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkLineCodeUnique(ProductionLineDTO dto) {
        ProductionLine productionLine = productionLineConvert.toEntity(dto);
        Long productionLineId = StringUtils.isNull(productionLine.getId()) ? -1L : productionLine.getId();
        ProductionLineVO source = productionLineMapper.selectByLineAndOrg(
                productionLine.getLineCode(), productionLine.getOrgCode());
        ProductionLine existingProductionLine = source == null
                ? null : productionLineConvert.toEntityFromVo(source);
        return StringUtils.isNull(existingProductionLine)
                || existingProductionLine.getId().longValue() == productionLineId.longValue();
    }

    /**
     * 批量删除产线信息。
     *
     * @param ids 产线标识数组
     * @return 删除的数据量
     */
    @Override
    public int deleteProductionLineByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
