package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.OrganizationConvert;
import com.hk.basicdata.convert.ProductionLineConvert;
import com.hk.basicdata.domain.Organization;
import com.hk.basicdata.domain.ProductionLine;
import com.hk.basicdata.domain.dto.ProductionLineDTO;
import com.hk.basicdata.domain.vo.OrganizationVO;
import com.hk.basicdata.domain.vo.ProductionLineVO;
import com.hk.basicdata.mapper.OrganizationMapper;
import com.hk.basicdata.mapper.ProductionLineMapper;
import com.hk.basicdata.service.IProductionLineService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    @Resource
    private OrganizationMapper organizationMapper;

    @Resource
    private OrganizationConvert organizationConvert;

    /**
     * 根据条件及当前页面数据权限查询产线列表。
     *
     * @param query 查询条件
     * @return 产线信息列表
     */
    @Override
    public List<ProductionLineVO> selectProductionLineList(ProductionLineDTO query) {
        List<ProductionLineVO> rows = queryWithDataPermission(ProductionLineMapper.class, "selectProductionLineList",
                () -> productionLineMapper.selectProductionLineList(query));
        return invoke(rows, true);
    }

    /**
     * 批量组装所属组织，根据参数决定关联查询是否执行当前页面的数据权限过滤。
     * 无权限或不存在的关联对象返回空，保留原集合、顺序及分页信息。
     *
     * @param rows 已经过主查询权限过滤的列表数据
     * @param dataPermission 是否对关联查询启用数据权限过滤
     * @return 完成关联组装的原集合
     */
    @Override
    protected List<ProductionLineVO> invoke(List<ProductionLineVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (ProductionLineVO row : rows) {
            if (row.getOrgId() != null && row.getOrgId() > 0L) {
                ids.add(row.getOrgId());
            }
        }
        List<Long> relatedIds = new ArrayList<>(ids);
        Map<Long, OrganizationVO> relatedById = new HashMap<>();
        for (int offset = 0; offset < relatedIds.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<Long> batch = relatedIds.subList(offset,
                    Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, relatedIds.size()));
            List<Organization> related;
            if (dataPermission) {
                related = queryWithDataPermission(OrganizationMapper.class, "selectList",
                        () -> organizationMapper.selectList(Wrappers.<Organization>lambdaQuery().in(Organization::getId, batch)));
            } else {
                related = organizationMapper.selectList(Wrappers.<Organization>lambdaQuery().in(Organization::getId, batch));
            }
            for (Organization record : related) {
                relatedById.put(record.getId(), organizationConvert.toVo(record));
            }
        }
        for (ProductionLineVO row : rows) {
            row.setOrganization(relatedById.get(row.getOrgId()));
        }
        return rows;
    }

    /**
     * 校验产线编码是否唯一。
     *
     * @param dto 产线信息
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
    @Transactional(rollbackFor = Exception.class)
    public int deleteProductionLineByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
