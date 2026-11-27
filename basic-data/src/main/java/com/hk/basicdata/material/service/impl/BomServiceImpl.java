package com.hk.basicdata.material.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.BomConvert;
import com.hk.basicdata.material.convert.ItemConvert;
import com.hk.basicdata.material.domain.vo.BomStructureVO;
import com.hk.basicdata.material.domain.Bom;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.domain.dto.BomDTO;
import com.hk.basicdata.material.domain.vo.BomVO;
import com.hk.basicdata.material.domain.vo.ItemVO;
import com.hk.basicdata.material.mapper.BomMapper;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.material.service.IBomService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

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
        List<BomVO> rows = queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectBomList",
                () -> bomMapper.selectBomList(query));
        return invoke(rows, query == null || !query.isSkipDataPermission());
    }

    /**
     * 按版本精确查询全部 BOM，并补充物料与父件数据，不使用页面权限条件。
     *
     * @param version 版本号
     * @return 对应版本的全部 BOM
     * @throws ServiceException 版本号为空时抛出
     */
    @Override
    public List<BomVO> selectBomListByVersion(String version) {
        if (StringUtils.isBlank(version)) {
            throw new ServiceException("版本号不能为空");
        }
        List<Bom> records = bomMapper.selectList(Wrappers.<Bom>lambdaQuery().eq(Bom::getVersion, version));
        return invoke(bomConvert.toVoList(records), false);
    }

    /**
     * 按层批量展开父件下的所有 BOM，同版本父件只访问一次，防止循环引用和重复展开。
     * 查询结果为关系平铺集合，保留共享子件与不同版本，不使用页面权限条件。
     *
     * @param parentMaterialCode 起始父件编码
     * @return 全部可达 BOM 关系及其关联物料
     * @throws ServiceException 父件编码为空时抛出
     */
    @Override
    public List<BomVO> selectBomListByParentMaterialCode(String parentMaterialCode) {
        if (StringUtils.isBlank(parentMaterialCode)) {
            throw new ServiceException("父件编码不能为空");
        }
        List<Bom> current = bomMapper.selectList(Wrappers.<Bom>lambdaQuery()
                .eq(Bom::getParentMaterialCode, parentMaterialCode));
        Map<Long, Bom> result = new LinkedHashMap<>();
        Map<String, Set<String>> visited = new HashMap<>();
        for (Bom record : current) {
            visited.computeIfAbsent(record.getVersion(), key -> new LinkedHashSet<>()).add(parentMaterialCode);
        }
        while (!current.isEmpty()) {
            Map<String, List<String>> nextParents = new LinkedHashMap<>();
            for (Bom record : current) {
                result.putIfAbsent(record.getId(), record);
                if (StringUtils.isNotBlank(record.getMaterialCode())
                        && visited.computeIfAbsent(record.getVersion(), key -> new LinkedHashSet<>())
                        .add(record.getMaterialCode())) {
                    nextParents.computeIfAbsent(record.getVersion(), key -> new ArrayList<>())
                            .add(record.getMaterialCode());
                }
            }
            List<Bom> next = new ArrayList<>();
            for (Map.Entry<String, List<String>> entry : nextParents.entrySet()) {
                List<String> codes = entry.getValue();
                for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
                    List<String> batch = codes.subList(offset,
                            Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
                    next.addAll(bomMapper.selectList(Wrappers.<Bom>lambdaQuery()
                            .eq(Bom::getVersion, entry.getKey()).in(Bom::getParentMaterialCode, batch)));
                }
            }
            current = next;
        }
        return invoke(bomConvert.toVoList(new ArrayList<>(result.values())), false);
    }

    /**
     * 按物料编码批量组装物料与父件，根据参数决定关联查询是否执行当前页面的数据权限过滤。
     * 无权限或不存在的关联对象保持为空；权限字段与物料属性不一致时需显式补充查询映射，
     * 不得绕过权限查询回退到未过滤数据。原列表实例、顺序及分页总数保持不变。
     *
     * @param rows           已经过主查询权限过滤的 BOM 分页数据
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
        List<Item> related = BatchQueryUtils.query(materialCodes, batch -> {
            if (dataPermission) {
                return queryWithDataPermission(ItemMapper.class, "selectList",
                        () -> itemMapper.selectList(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, batch)));
            } else {
                return itemMapper.selectList(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, batch));
            }
        });
        related.forEach(item -> materials.put(item.getItemCode(), itemConvert.toVo(item)));
        for (BomVO row : rows) {
            row.setMaterial(materials.get(row.getMaterialCode()));
            row.setParentMaterial(materials.get(row.getParentMaterialCode()));
        }
        return rows;
    }

    /**
     * 查询物料的直接父件和全部层级下级BOM结构。
     * 父件只反查一层并按列表返回；下级关系由一条递归SQL一次取回全部层级，
     * 再按版本独立嵌套为 BomVO.children，不按行或按层循环访问数据库。
     * 子件节点只保留自身物料详情，父件详情由嵌套关系表达，不再回填。
     *
     * @param materialCode 当前物料编码
     * @param version 可选精确版本
     * @return 直接父件列表和嵌套全部层级的下级BOM结构
     * @throws ServiceException 参数不合法或存在循环引用时抛出
     */
    @Override
    public BomStructureVO selectBomStructureByMaterialCode(String materialCode, String version) {
        if (StringUtils.isBlank(materialCode) || materialCode.trim().length() > 64) {
            throw new ServiceException("物料编码不能为空且不能超过64个字符");
        }
        String code = materialCode.trim();
        String selectedVersion = StringUtils.isBlank(version) ? null : version.trim();
        if (selectedVersion != null && selectedVersion.length() > 64) {
            throw new ServiceException("BOM版本不能超过64个字符");
        }
        List<BomVO> parents = queryWithDataPermission("selectBomParentRelations",
                () -> bomMapper.selectBomParentRelations(code, selectedVersion));
        List<BomVO> relations = bomMapper.selectBomDescendantRelations(code, selectedVersion);
        List<BomVO> rows = new ArrayList<>(relations.size() + parents.size());
        rows.addAll(relations);
        rows.addAll(parents);
        invoke(rows, true);
        relations.forEach(row -> row.setParentMaterial(null));
        List<BomVO> parentBomList = new ArrayList<>(parents);
        parentBomList.sort(Comparator.comparing(BomVO::getParentMaterialCode,
                        Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(BomVO::getVersion, Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)));
        BomStructureVO result = new BomStructureVO();
        result.setMaterialCode(code);
        result.setVersion(selectedVersion);
        result.setParentBomList(parentBomList);
        result.setBomList(buildBomStructure(code, relations));
        return result;
    }

    /**
     * 按版本索引已取回的下级关系，并为每个版本独立展开子件树。
     * 递归SQL保证同一版本关系完整，同一子装配在不同父件下分别构建节点。
     *
     * @param materialCode 树根物料编码
     * @param relations 一次取回的全部层级下级关系
     * @return 按版本升序、同版本按子件编码排序的子件BOM结构
     * @throws ServiceException 任一版本存在循环引用时抛出
     */
    private List<BomVO> buildBomStructure(String materialCode, List<BomVO> relations) {
        Map<String, List<BomVO>> relationsByVersion = new TreeMap<>();
        for (BomVO row : relations) {
            relationsByVersion.computeIfAbsent(structureKey(row.getVersion()), key -> new ArrayList<>()).add(row);
        }
        List<BomVO> bomList = new ArrayList<>();
        for (List<BomVO> versionRelations : relationsByVersion.values()) {
            Map<String, List<BomVO>> childrenByParent = new HashMap<>();
            for (BomVO row : versionRelations) {
                childrenByParent.computeIfAbsent(structureKey(row.getParentMaterialCode()),
                        key -> new ArrayList<>()).add(row);
            }
            Set<String> path = new LinkedHashSet<>();
            path.add(structureKey(materialCode));
            bomList.addAll(buildBomChildren(versionRelations.get(0).getVersion(), materialCode,
                    childrenByParent, path));
        }
        return bomList;
    }

    /**
     * 独立展开当前分支，同一子装配可在不同分支出现，当前路径内重复物料判定为循环。
     *
     * @param parentCode 当前父物料编码
     * @param version 当前独立展开的版本
     * @param childrenByParent 当前版本按父物料索引的BOM关系
     * @param path 当前分支已访问的物料编码
     * @return 当前父物料的子件列表，叶子返回空列表
     * @throws ServiceException 当前分支存在循环引用时抛出
     */
    private List<BomVO> buildBomChildren(String parentCode, String version,
            Map<String, List<BomVO>> childrenByParent, Set<String> path) {
        List<BomVO> rows = new ArrayList<>(childrenByParent.getOrDefault(structureKey(parentCode), List.of()));
        rows.sort(Comparator.comparing(BomVO::getMaterialCode, String.CASE_INSENSITIVE_ORDER));
        for (BomVO row : rows) {
            String childKey = structureKey(row.getMaterialCode());
            if (!path.add(childKey)) {
                throw new ServiceException("BOM版本" + version + "存在循环引用：" + String.join(" → ", path) + " → " + row.getMaterialCode());
            }
            row.setChildren(buildBomChildren(row.getMaterialCode(), version, childrenByParent, path));
            path.remove(childKey);
        }
        return rows;
    }

    /**
     * 按项目编码约定规范化结构索引，忽略大小写、重音及尾部空格。
     *
     * @param value 物料编码或版本号
     * @return 规范化索引键
     */
    private String structureKey(String value) {
        return value == null ? "" : Normalizer.normalize(value.stripTrailing(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /**
     * 仅根据父件编码、物料编码、版本号校验唯一性，不排除当前记录。
     *
     * @param parentMaterialCode 父件编码
     * @param materialCode       物料编码
     * @param version            版本号
     * @return 未存在相同唯一字段组合时返回 true
     */
    @Override
    public boolean checkBusinessKeyUnique(String parentMaterialCode, String materialCode, String version) {
        return bomMapper.selectByBusinessKey(parentMaterialCode, materialCode, version) == null;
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
