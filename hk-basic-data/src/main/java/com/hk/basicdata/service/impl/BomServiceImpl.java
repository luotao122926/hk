package com.hk.basicdata.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.BomConvert;
import com.hk.basicdata.convert.ItemConvert;
import com.hk.basicdata.domain.Bom;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.dto.BomDTO;
import com.hk.basicdata.domain.vo.BomVO;
import com.hk.basicdata.domain.vo.ItemVO;
import com.hk.basicdata.mapper.BomMapper;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.service.IBomService;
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
 * 标准BOM数据服务实现。
 *
 * @author hk
 * @date 2026-08-26 16:00:00
 */
@Service
public class BomServiceImpl extends BaseServiceImpl<BomMapper, Bom, BomVO> implements IBomService {

    @Resource
    private BomMapper bomMapper;

    @Resource
    private BomConvert bomConvert;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private ItemConvert itemConvert;

    /**
     * 根据条件查询标准BOM数据列表。
     *
     * @param query 查询条件
     * @return 标准BOM数据列表
     */
    @Override
    public List<BomVO> selectBomList(BomDTO query) {
        List<BomVO> rows = queryWithDataPermission(BomMapper.class, "selectBomList",
                () -> bomMapper.selectBomList(query));
        return invoke(rows, true);
    }

    /**
     * 按物料编码批量组装物料与父件，根据参数决定关联查询是否执行当前页面的数据权限过滤。
     * 无权限或不存在的关联对象保持为空；权限字段与物料属性不一致时需显式补充查询映射，
     * 不得绕过权限查询回退到未过滤数据。原列表实例、顺序及分页总数保持不变。
     *
     * @param rows 已经过主查询权限过滤的 BOM 分页数据
     * @param dataPermission 是否对关联查询启用数据权限过滤
     * @return 完成关联组装的原 BOM 集合
     */
    @Override
    protected List<BomVO> invoke(List<BomVO> rows, boolean dataPermission) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        Set<String> codes = new LinkedHashSet<>();
        for (BomVO row : rows) {
            if (StringUtils.isNotBlank(row.getMaterialCode())) {
                codes.add(row.getMaterialCode());
            }
            if (StringUtils.isNotBlank(row.getParentMaterialCode())) {
                codes.add(row.getParentMaterialCode());
            }
        }
        List<String> materialCodes = new ArrayList<>(codes);
        Map<String, ItemVO> materials = new HashMap<>();
        for (int offset = 0; offset < materialCodes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = materialCodes.subList(offset,
                    Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, materialCodes.size()));
            List<Item> related;
            if (dataPermission) {
                related = queryWithDataPermission(ItemMapper.class, "selectList",
                        () -> itemMapper.selectList(Wrappers.<Item>lambdaQuery().in(Item::getMaterialCode, batch)));
            } else {
                related = itemMapper.selectList(Wrappers.<Item>lambdaQuery().in(Item::getMaterialCode, batch));
            }
            related.forEach(item -> materials.put(item.getMaterialCode(), itemConvert.toVo(item)));
        }
        for (BomVO row : rows) {
            row.setMaterial(materials.get(row.getMaterialCode()));
            row.setParentMaterial(materials.get(row.getParentMaterialCode()));
        }
        return rows;
    }

    /**
     * 校验父件、物料和版本组合是否唯一。
     *
     * @param dto 标准BOM数据
     * @return 唯一时返回 true
     */
    @Override
    public boolean checkBusinessKeyUnique(BomDTO dto) {
        Bom bom = bomConvert.toEntity(dto);
        Long currentId = StringUtils.isNull(bom.getId()) ? -1L : bom.getId();
        BomVO source = bomMapper.selectByBusinessKey(
                bom.getParentMaterialCode(), bom.getMaterialCode(), bom.getVersion());
        Bom existing = source == null ? null : bomConvert.toEntityFromVo(source);
        return StringUtils.isNull(existing) || existing.getId().longValue() == currentId.longValue();
    }

    /**
     * 批量删除标准BOM数据。
     *
     * @param ids BOM标识数组
     * @return 删除的数据量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteBomByIds(Long[] ids) {
        return removeBatchByIds(Arrays.asList(ids)) ? ids.length : 0;
    }
}
