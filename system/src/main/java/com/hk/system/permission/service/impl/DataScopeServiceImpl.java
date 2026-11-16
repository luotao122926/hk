package com.hk.system.permission.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.security.permission.model.DataPermissionConditionSnapshot;
import com.hk.common.security.permission.model.DataScopePermission;
import com.hk.common.security.permission.model.DataScopePermissionBranch;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.common.security.permission.enums.DataPermissionValueType;
import com.hk.common.security.permission.DataPermissionMetadata;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.resource.convert.ColumnConvert;
import com.hk.system.permission.convert.DataScopeColumnConvert;
import com.hk.system.permission.convert.DataScopeConvert;
import com.hk.system.resource.convert.PageConvert;
import com.hk.system.resource.domain.Column;
import com.hk.system.permission.domain.DataScope;
import com.hk.system.permission.domain.DataScopeColumn;
import com.hk.system.organization.domain.Dept;
import com.hk.system.resource.domain.Page;
import com.hk.system.permission.domain.Role;
import com.hk.system.permission.domain.dto.DataScopeColumnDTO;
import com.hk.system.permission.domain.dto.DataScopeDTO;
import com.hk.system.permission.domain.vo.DataScopeVO;
import com.hk.system.permission.enums.DeptDataScope;
import com.hk.system.resource.mapper.ColumnMapper;
import com.hk.system.permission.mapper.DataScopeColumnMapper;
import com.hk.system.permission.mapper.DataScopeMapper;
import com.hk.system.organization.mapper.DeptMapper;
import com.hk.system.resource.mapper.PageMapper;
import com.hk.system.permission.mapper.RoleMapper;
import com.hk.system.permission.mapper.RolePageMapper;
import com.hk.system.permission.service.IDataScopeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色数据权限管理与登录快照装配；空数据源键强制使用默认主库。
 *
 * @author hk
 * @date 2026-10-15 17:45:00
 */
@Service
public class DataScopeServiceImpl extends BaseServiceImpl<DataScopeMapper, DataScope, DataScopeVO>
        implements IDataScopeService {

    @Resource
    private DataScopeColumnMapper columnScopeMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private RolePageMapper rolePageMapper;

    @Resource
    private DeptMapper deptMapper;

    @Resource
    private PageMapper pageMapper;

    @Resource
    private ColumnMapper columnMapper;

    @Resource
    private DataScopeConvert scopeConvert;

    @Resource
    private DataScopeColumnConvert columnConvert;

    @Resource
    private PageConvert pageConvert;

    @Resource
    private ColumnConvert resourceColumnConvert;

    @Override
    public Map<String, Object> selectMetadataByRoleId(Long roleId) {
        if (roleId == null || roleMapper.selectById(roleId) == null) {
            throw new ServiceException("角色不存在");
        }
        List<Long> authorizedPages = rolePageMapper.selectDataScopePageIds(roleId);
        List<Page> pages = authorizedPages.isEmpty() ? List.of() : pageMapper.selectList(Wrappers.<Page>lambdaQuery()
                .in(Page::getId, authorizedPages)
                .eq(Page::getStatus, UserConstants.NORMAL)
                .orderByAsc(Page::getParentId, Page::getOrderNum, Page::getId));
        List<Long> pageIds = pages.stream().map(Page::getId).toList();
        List<Column> columns = pageIds.isEmpty() ? List.of() : columnMapper.selectList(Wrappers.<Column>lambdaQuery()
                .in(Column::getPageId, pageIds)
                .eq(Column::getStatus, UserConstants.NORMAL)
                .in(Column::getDataType, DataPermissionMetadata.FILTERABLE_DATA_TYPES)
                .orderByAsc(Column::getOrderNum, Column::getId));
        return Map.of("pages", pageConvert.toVoList(pages), "columns", resourceColumnConvert.toVoList(columns));
    }

    @Override
    public List<DataScopeVO> selectByRoleId(Long roleId) {
        List<DataScope> scopes = baseMapper.selectList(Wrappers.<DataScope>lambdaQuery()
                .eq(DataScope::getRoleId, roleId).orderByAsc(DataScope::getId));
        if (scopes.isEmpty()) {
            return List.of();
        }
        Map<Long, List<DataScopeColumn>> children = loadColumns(scopes);
        return scopes.stream().map(scope -> {
            DataScopeVO view = scopeConvert.toVo(scope);
            view.setColumns(columnConvert.toVoList(children.getOrDefault(scope.getId(), List.of())));
            return view;
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int replaceRoleDataScope(Long roleId, List<DataScopeDTO> requests) {
        if (roleId == null || requests == null || requests.size() > 100) {
            throw new ServiceException("角色与规则集合必须填写，最多配置 100 条规则");
        }
        Role role = roleMapper.selectOne(Wrappers.<Role>lambdaQuery().eq(Role::getId, roleId).last("FOR UPDATE"));
        if (role == null || role.isAdmin()) {
            throw new ServiceException("角色不存在或不允许修改超级管理员权限");
        }
        List<Long> authorizedPages = rolePageMapper.selectDataScopePageIds(roleId);
        Map<Long, Page> pages = authorizedPages.isEmpty() ? Map.of() : pageMapper.selectByIds(authorizedPages).stream()
                .collect(Collectors.toMap(Page::getId, page -> page));
        Map<Long, Column> columns = authorizedPages.isEmpty() ? Map.of() : columnMapper.selectList(Wrappers.<Column>lambdaQuery()
                        .in(Column::getPageId, authorizedPages)
                        .eq(Column::getStatus, UserConstants.NORMAL)
                        .in(Column::getDataType, DataPermissionMetadata.FILTERABLE_DATA_TYPES)).stream()
                .collect(Collectors.toMap(Column::getId, column -> column));
        Set<Long> departments = deptMapper.selectList(Wrappers.emptyWrapper()).stream()
                .map(Dept::getId).collect(Collectors.toSet());
        List<DataScope> scopes = new ArrayList<>();
        List<List<DataScopeColumn>> conditions = new ArrayList<>();
        Date now = new Date();
        String username = SecurityUtils.getUsername();
        for (DataScopeDTO request : requests) {
            if (request == null || request.getScopeName() == null || request.getScopeName().isBlank()
                    || request.getScopeName().length() > 100
                    || DeptDataScope.fromCode(request.getDataScope()) == null) {
                throw new ServiceException("请填写权限名称和有效的数据范围");
            }
            request.setRoleId(roleId);
            request.setIncludeChildren(Boolean.TRUE.equals(request.getIncludeChildren()));
            if (request.getRemark() != null && request.getRemark().length() > 500) {
                throw new ServiceException("备注不能超过 500 字符");
            }
            request.setStatus(request.getStatus() == null ? CommonStatus.ENABLED.getCode() : request.getStatus());
            if (!Set.of("0", "1").contains(request.getStatus())) {
                throw new ServiceException("权限状态不合法");
            }
            List<Long> ids = request.getDeptIds() == null ? List.of() : request.getDeptIds();
            if (DeptDataScope.CUSTOM.getCode().equals(request.getDataScope()) && (ids.isEmpty() || !departments.containsAll(ids))) {
                throw new ServiceException("自定义范围必须选择有效部门");
            }
            if (!DeptDataScope.CUSTOM.getCode().equals(request.getDataScope())) {
                request.setDeptIds(List.of());
                request.setIncludeChildren(false);
            }
            List<DataScopeColumnDTO> inputs = request.getColumns() == null ? List.of() : request.getColumns();
            if (inputs.size() > 100) {
                throw new ServiceException("每条规则最多配置 100 个字段条件");
            }
            List<DataScopeColumn> children = new ArrayList<>();
            Map<Long, Set<String>> pageSignatures = new LinkedHashMap<>();
            for (DataScopeColumnDTO input : inputs) {
                if (input == null) {
                    throw new ServiceException("字段条件不能为空");
                }
                Page page = pages.get(input.getPageId());
                Column column = columns.get(input.getColumnId());
                if (page == null || column == null || !Objects.equals(column.getPageId(), input.getPageId())
                        || !CommonStatus.ENABLED.getCode().equals(page.getStatus()) || !CommonStatus.ENABLED.getCode().equals(column.getStatus())
                        || !DataPermissionMetadata.FILTERABLE_DATA_TYPES.contains(Objects.toString(column.getDataType(), ""))) {
                    throw new ServiceException("请选择该角色已授权的有效页面及页面内支持过滤的字段");
                }
                DataPermissionMetadata.validateProperty(column.getColumnCode());
                input.setPageName(page.getPageName());
                input.setColumnLabel(column.getColumnName());
                input.setFieldCode(column.getColumnCode());
                input.setDataType(column.getDataType());
                input.setDataSource(column.getDataSource());
                input.setValueType(input.getValueType() == null ? DataPermissionValueType.FIXED.name() : input.getValueType());
                DataPermissionMetadata.validateValues(input.getDataType(), input.getOperator(),
                        input.getValueType(), input.getValueContent());
                input.setStatus(CommonStatus.ENABLED.getCode());
                input.setOrderNum(children.size());
                if (input.getValueLabels() != null && (input.getValueLabels().size() > 100
                        || input.getValueLabels().stream().anyMatch(value -> value == null || value.length() > 500))) {
                    throw new ServiceException("条件展示标签超出允许长度");
                }
                DataScopeColumn entity = columnConvert.toEntity(input);
                entity.setId(null);
                entity.setCreateBy(username);
                entity.setCreateTime(now);
                String signature = input.getFieldCode() + "|" + input.getOperator() + "|"
                        + input.getValueType() + "|" + entity.getValueContent();
                Set<String> signatures = pageSignatures.computeIfAbsent(input.getPageId(), key -> new LinkedHashSet<>());
                if (!signatures.add(signature)) {
                    throw new ServiceException("同一页面存在重复字段条件");
                }
                children.add(entity);
            }
            DataScope scope = scopeConvert.toEntity(request);
            scope.setId(null);
            scope.setCreateBy(username);
            scope.setCreateTime(now);
            scopes.add(scope);
            conditions.add(children);
        }
        List<DataScope> old = baseMapper.selectList(Wrappers.<DataScope>lambdaQuery().eq(DataScope::getRoleId, roleId));
        if (!old.isEmpty()) {
            columnScopeMapper.delete(Wrappers.<DataScopeColumn>lambdaQuery()
                    .in(DataScopeColumn::getDataScopeId, old.stream().map(DataScope::getId).toList()));
            baseMapper.deleteByIds(old.stream().map(DataScope::getId).toList());
        }
        baseMapper.batchInsert(scopes);
        List<DataScopeColumn> children = new ArrayList<>();
        for (int index = 0; index < scopes.size(); index++) {
            Long scopeId = scopes.get(index).getId();
            if (scopeId == null) {
                throw new ServiceException("数据权限主表未返回生成的主键");
            }
            for (DataScopeColumn child : conditions.get(index)) {
                child.setDataScopeId(scopeId);
                child.setScopeName(scopes.get(index).getScopeName());
                children.add(child);
            }
        }
        if (!children.isEmpty()) {
            columnScopeMapper.batchInsert(children);
        }
        return 1;
    }

    /**
     * 复用已认证用户和有效角色构建数据权限；未配置时不限制数据，异常规则延迟到受控查询拒绝。
     *
     * @param user    数据库最新用户信息
     * @param roleIds 统一权限服务已校验的有效角色标识
     * @return 登录态数据权限快照
     */
    @Override
    public DataScopePermission getDataScope(UserVO user, List<Long> roleIds) {
        Long userId = user.getId();
        DataScopePermission snapshot = new DataScopePermission();
        snapshot.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
        snapshot.setUserId(userId);
        // 获取用户部门权限
        List<DataScope> scopes = UserConstants.isAdmin(userId) || roleIds.isEmpty() ? List.of()
                : baseMapper.selectList(Wrappers.<DataScope>lambdaQuery()
                .in(DataScope::getRoleId, roleIds).eq(DataScope::getStatus, UserConstants.NORMAL));
        if (scopes.isEmpty()) {
            return snapshot;
        }
        // 加载数据字段值筛选权限条件
        Map<Long, List<DataScopeColumn>> children = loadColumns(scopes);
        boolean includeChildren = scopes.stream().anyMatch(scope ->
                DeptDataScope.DEPT_AND_CHILD.getCode().equals(scope.getDataScope())
                        || (DeptDataScope.CUSTOM.getCode().equals(scope.getDataScope())
                        && Boolean.TRUE.equals(scope.getIncludeChildren())));
        List<Dept> departments = includeChildren ? deptMapper.selectList(Wrappers.emptyWrapper()) : List.of();
        Map<String, Set<Long>> descendantsByAncestor = new HashMap<>();
        // 组装部门层级关系
        for (Dept dept : departments) {
            String ancestors = dept.getAncestors();
            if (ancestors == null) {
                continue;
            }
            for (String ancestor : ancestors.split(",")) {
                descendantsByAncestor.computeIfAbsent(ancestor.trim(), key -> new LinkedHashSet<>()).add(dept.getId());
            }
        }
        try {
            // 组装数据列权限分支
            for (DataScope scope : scopes) {
                DeptDataScope range = DeptDataScope.fromCode(scope.getDataScope());
                if (range == null) {
                    throw new ServiceException("数据权限部门范围无效，请重新配置规则");
                }
                List<DataScopeColumn> scopeColumns = children.getOrDefault(scope.getId(), List.of());
                DataScopePermissionBranch branch = new DataScopePermissionBranch();
                branch.setRoleId(scope.getRoleId());
                // 全部数据权限于当前人的权限额外处理
                branch.setAllData(range == DeptDataScope.ALL);
                branch.setSelfData(range == DeptDataScope.SELF);
                // 组装所有有权限部门集合
                Set<Long> roots = new LinkedHashSet<>();
                if (range == DeptDataScope.CUSTOM) {
                    roots.addAll(scopeConvert.jsonToLongList(scope.getDeptIds()));
                    if (roots.isEmpty()) {
                        throw new ServiceException("自定义数据权限未配置部门，请重新配置规则");
                    }
                } else if (range == DeptDataScope.DEPT || range == DeptDataScope.DEPT_AND_CHILD) {
                    if (user.getDeptId() == null) {
                        throw new ServiceException("当前用户未配置部门，无法加载部门数据权限");
                    }
                    roots.add(user.getDeptId());
                }
                branch.getDeptIds().addAll(roots);
                if (range == DeptDataScope.DEPT_AND_CHILD
                        || (range == DeptDataScope.CUSTOM
                        && Boolean.TRUE.equals(scope.getIncludeChildren()))) {
                    for (Long root : roots) {
                        branch.getDeptIds().addAll(descendantsByAncestor.getOrDefault(root.toString(), Set.of()));
                    }
                }
                Set<String> deduplicated = new LinkedHashSet<>();
                // 组装数据权限条件
                for (DataScopeColumn column : scopeColumns) {
                    if (!CommonStatus.ENABLED.getCode().equals(column.getStatus())) {
                        throw new ServiceException("数据权限条件已停用，请重新配置规则");
                    }
                    String signature = column.getPageId() + "|" + column.getFieldCode() + "|" + column.getOperator() + "|"
                            + column.getValueType() + "|" + column.getValueContent();
                    if (deduplicated.add(signature)) {
                        DataPermissionConditionSnapshot condition = new DataPermissionConditionSnapshot();
                        condition.setFieldCode(column.getFieldCode());
                        condition.setDataType(column.getDataType());
                        condition.setOperator(column.getOperator());
                        condition.setValueType(column.getValueType());
                        condition.setValues(columnConvert.jsonToStringList(column.getValueContent()));
                        branch.getPageConditions().computeIfAbsent(column.getPageId(), key -> new ArrayList<>())
                                .add(condition);
                    }
                }
                snapshot.getBranches().add(branch);
            }
        } catch (ServiceException exception) {
            snapshot.getBranches().clear();
            snapshot.setConfigurationError(exception.getMessage());
        }
        return snapshot;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removePageReferences(Long[] pageIds) {
        removeReferences(pageIds, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeColumnReferences(Long[] columnIds) {
        removeReferences(columnIds, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByRoleId(Long roleId) {
        deleteByRoleIds(List.of(roleId));
    }

    /**
     * 汇总查询角色规则后统一删除主从配置，避免逐角色读取数据库。
     *
     * @param roleIds 角色标识集合
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByRoleIds(Collection<Long> roleIds) {
        List<DataScope> scopes = BatchQueryUtils.query(roleIds, batch -> baseMapper.selectList(
                Wrappers.<DataScope>lambdaQuery().in(DataScope::getRoleId, batch)));
        if (!scopes.isEmpty()) {
            columnScopeMapper.delete(Wrappers.<DataScopeColumn>lambdaQuery()
                    .in(DataScopeColumn::getDataScopeId, scopes.stream().map(DataScope::getId).toList()));
            baseMapper.deleteByIds(scopes.stream().map(DataScope::getId).toList());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void synchronizeMetadata(Set<Long> pageIds, Set<Long> columnIds) {
        if (pageIds.isEmpty() && columnIds.isEmpty()) {
            return;
        }
        List<DataScopeColumn> references = columnScopeMapper.selectList(Wrappers.<DataScopeColumn>lambdaQuery()
                .and(query -> query.in(!pageIds.isEmpty(), DataScopeColumn::getPageId, pageIds)
                        .or().in(!columnIds.isEmpty(), DataScopeColumn::getColumnId, columnIds)));
        if (references.isEmpty()) {
            return;
        }
        Map<Long, Page> pages = pageMapper.selectByIds(references.stream().map(DataScopeColumn::getPageId).distinct().toList())
                .stream().collect(Collectors.toMap(Page::getId, page -> page));
        Map<Long, Column> columns = columnMapper.selectByIds(references.stream().map(DataScopeColumn::getColumnId).distinct().toList())
                .stream().collect(Collectors.toMap(Column::getId, column -> column));
        for (DataScopeColumn reference : references) {
            Page page = pages.get(reference.getPageId());
            Column column = columns.get(reference.getColumnId());
            if (page == null || column == null || !Objects.equals(column.getPageId(), reference.getPageId())
                    || !Objects.equals(column.getColumnCode(), reference.getFieldCode())
                    || !Objects.equals(column.getDataType(), reference.getDataType())
                    || !Objects.equals(column.getDataSource(), reference.getDataSource())
                    || !CommonStatus.ENABLED.getCode().equals(column.getStatus()) || !CommonStatus.ENABLED.getCode().equals(page.getStatus())) {
                throw new ServiceException("页面或列已被数据权限引用，请先移除对应条件再变更字段语义或停用");
            }
            reference.setPageName(page.getPageName());
            reference.setColumnLabel(column.getColumnName());
            reference.setUpdateBy(SecurityUtils.getUsername());
            reference.setUpdateTime(new Date());
        }
        columnScopeMapper.batchUpdate(references);
    }

    /**
     * 批量加载主权限的所有条件，避免循环查询。
     *
     * @param scopes 主权限集合
     * @return 按主权限分组的条件
     */
    private Map<Long, List<DataScopeColumn>> loadColumns(List<DataScope> scopes) {
        return columnScopeMapper.selectList(Wrappers.<DataScopeColumn>lambdaQuery()
                        .in(DataScopeColumn::getDataScopeId, scopes.stream().map(DataScope::getId).toList())
                        .orderByAsc(DataScopeColumn::getOrderNum, DataScopeColumn::getId)).stream()
                .collect(Collectors.groupingBy(DataScopeColumn::getDataScopeId, LinkedHashMap::new, Collectors.toList()));
    }

    /**
     * 删除外部资源引用并收敛受影响规则，不将已清空的规则变为默认授权。
     *
     * @param ids  外部资源标识
     * @param page 是否按页面删除
     */
    private void removeReferences(Long[] ids, boolean page) {
        if (ids == null || ids.length == 0) {
            return;
        }
        List<DataScopeColumn> affected = columnScopeMapper.selectList(Wrappers.<DataScopeColumn>lambdaQuery()
                .in(page ? DataScopeColumn::getPageId : DataScopeColumn::getColumnId, Arrays.asList(ids)));
        if (affected.isEmpty()) {
            return;
        }
        Set<Long> scopeIds = affected.stream().map(DataScopeColumn::getDataScopeId).collect(Collectors.toSet());
        List<DataScope> scopes = baseMapper.selectByIds(scopeIds);
        columnScopeMapper.deleteByIds(affected.stream().map(DataScopeColumn::getId).toList());
        Set<Long> remaining = columnScopeMapper.selectList(Wrappers.<DataScopeColumn>lambdaQuery()
                        .in(DataScopeColumn::getDataScopeId, scopeIds)).stream().map(DataScopeColumn::getDataScopeId)
                .collect(Collectors.toSet());
        List<DataScope> emptied = scopes.stream().filter(scope -> !remaining.contains(scope.getId())).toList();
        for (DataScope scope : emptied) {
            scope.setStatus(CommonStatus.DISABLED.getCode());
            scope.setUpdateBy(SecurityUtils.getUsername());
            scope.setUpdateTime(new Date());
        }
        if (!emptied.isEmpty()) {
            baseMapper.batchUpdate(emptied);
        }
    }


}

