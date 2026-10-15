package com.hk.system.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.model.DataScopePermissionBranch;
import com.hk.common.core.model.DataPermissionConditionSnapshot;
import com.hk.common.core.model.DataScopePermission;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.common.security.permission.DataPermissionMetadata;
import com.hk.common.security.enums.DataPermissionValueType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.DataScopeConvert;
import com.hk.system.convert.DataScopeColumnConvert;
import com.hk.system.convert.PageConvert;
import com.hk.system.convert.ColumnConvert;
import com.hk.system.domain.Column;
import com.hk.system.domain.DataScope;
import com.hk.system.domain.DataScopeColumn;
import com.hk.system.domain.Dept;
import com.hk.system.domain.Page;
import com.hk.system.domain.Role;
import com.hk.system.domain.User;
import com.hk.system.domain.UserRole;
import com.hk.system.domain.dto.DataScopeColumnDTO;
import com.hk.system.domain.dto.DataScopeDTO;
import com.hk.system.domain.vo.DataScopeVO;
import com.hk.system.mapper.ColumnMapper;
import com.hk.system.mapper.DataScopeColumnMapper;
import com.hk.system.mapper.DataScopeMapper;
import com.hk.system.mapper.DeptMapper;
import com.hk.system.mapper.PageMapper;
import com.hk.system.mapper.RoleMapper;
import com.hk.system.mapper.RolePageMapper;
import com.hk.system.mapper.RoleColumnMapper;
import com.hk.system.mapper.UserMapper;
import com.hk.system.mapper.UserRoleMapper;
import com.hk.system.service.IDataScopeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色数据权限管理与登录快照装配；空数据源键强制使用默认主库。
 *
 * @author hk
 * @date 2026-10-14 15:00:00
 */
@Service
@DS("")
public class DataScopeServiceImpl extends BatchServiceImpl<DataScopeMapper, DataScope>
        implements IDataScopeService {

    @Resource
    private DataScopeColumnMapper columnScopeMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private UserRoleMapper userRoleMapper;
    @Resource
    private RoleMapper roleMapper;
    @Resource
    private RolePageMapper rolePageMapper;
    @Resource
    private RoleColumnMapper roleColumnMapper;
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
                .in(Page::getPageId, authorizedPages)
                .eq(Page::getStatus, UserConstants.NORMAL)
                .orderByAsc(Page::getParentId, Page::getOrderNum, Page::getPageId));
        List<Long> pageIds = pages.stream().map(Page::getPageId).toList();
        List<Long> authorizedColumns = pages.isEmpty() ? List.of() : roleColumnMapper.selectDataScopeColumnIds(roleId);
        List<Column> columns = authorizedColumns.isEmpty() ? List.of() : columnMapper.selectList(Wrappers.<Column>lambdaQuery()
                .in(Column::getColumnId, authorizedColumns)
                .in(Column::getPageId, pageIds)
                .eq(Column::getStatus, UserConstants.NORMAL)
                .in(Column::getDataType, DataPermissionMetadata.FILTERABLE_DATA_TYPES)
                .orderByAsc(Column::getOrderNum, Column::getColumnId));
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
            view.setColumns(children.getOrDefault(scope.getId(), List.of()).stream().map(columnConvert::toVo).toList());
            return view;
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int replaceRoleDataScope(Long roleId, List<DataScopeDTO> requests) {
        if (roleId == null || requests == null || requests.size() > 100) {
            throw new ServiceException("角色与规则集合必须填写，最多配置 100 条规则");
        }
        Role role = roleMapper.selectOne(Wrappers.<Role>lambdaQuery().eq(Role::getRoleId, roleId).last("FOR UPDATE"));
        if (role == null || role.isAdmin()) {
            throw new ServiceException("角色不存在或不允许修改超级管理员权限");
        }
        List<Long> authorizedPages = rolePageMapper.selectDataScopePageIds(roleId);
        List<Long> authorizedColumns = roleColumnMapper.selectDataScopeColumnIds(roleId);
        Map<Long, Page> pages = authorizedPages.isEmpty() ? Map.of() : pageMapper.selectByIds(authorizedPages).stream()
                .collect(Collectors.toMap(Page::getPageId, page -> page));
        Map<Long, Column> columns = authorizedColumns.isEmpty() ? Map.of() : columnMapper.selectByIds(authorizedColumns).stream()
                .collect(Collectors.toMap(Column::getColumnId, column -> column));
        Set<Long> departments = deptMapper.selectList(Wrappers.emptyWrapper()).stream()
                .map(Dept::getDeptId).collect(Collectors.toSet());
        List<DataScope> scopes = new ArrayList<>();
        List<List<DataScopeColumn>> conditions = new ArrayList<>();
        Date now = new Date();
        String username = SecurityUtils.getUsername();
        for (DataScopeDTO request : requests) {
            if (request == null || request.getScopeName() == null || request.getScopeName().isBlank()
                    || request.getScopeName().length() > 100
                    || !Set.of("1", "2", "3", "4", "5").contains(Objects.toString(request.getDataScope(), ""))) {
                throw new ServiceException("请填写权限名称和有效的数据范围");
            }
            request.setRoleId(roleId);
            request.setIncludeChildren(Boolean.TRUE.equals(request.getIncludeChildren()));
            if (request.getRemark() != null && request.getRemark().length() > 500) {
                throw new ServiceException("备注不能超过 500 字符");
            }
            request.setStatus(request.getStatus() == null ? UserConstants.NORMAL : request.getStatus());
            if (!Set.of("0", "1").contains(request.getStatus())) {
                throw new ServiceException("权限状态不合法");
            }
            List<Long> ids = request.getDeptIds() == null ? List.of() : request.getDeptIds();
            if ("2".equals(request.getDataScope()) && (ids.isEmpty() || !departments.containsAll(ids))) {
                throw new ServiceException("自定义范围必须选择有效部门");
            }
            if (!"2".equals(request.getDataScope())) {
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
                        || !UserConstants.NORMAL.equals(page.getStatus()) || !UserConstants.NORMAL.equals(column.getStatus())
                        || !DataPermissionMetadata.FILTERABLE_DATA_TYPES.contains(Objects.toString(column.getDataType(), ""))) {
                    throw new ServiceException("请选择该角色已授权且启用的受支持页面及其所属列");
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
                input.setStatus(UserConstants.NORMAL);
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
                children.add(child);
            }
        }
        if (!children.isEmpty()) {
            columnScopeMapper.batchInsert(children);
        }
        return 1;
    }

    @Override
    public DataScopePermission getDataScope(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("当前用户不存在");
        }
        DataScopePermission snapshot = new DataScopePermission();
        snapshot.setUserId(userId);
        if (user.isAdmin()) {
            DataScopePermissionBranch branch = new DataScopePermissionBranch();
            branch.setUserId(userId);
            branch.setAllData(true);
            snapshot.getBranches().add(branch);
            return snapshot;
        }
        List<Long> roleIds = userRoleMapper.selectList(Wrappers.<UserRole>lambdaQuery()
                .eq(UserRole::getUserId, userId)).stream().map(UserRole::getRoleId).distinct().toList();
        if (roleIds.isEmpty()) {
            return snapshot;
        }
        List<Long> enabled = roleMapper.selectList(Wrappers.<Role>lambdaQuery().in(Role::getRoleId, roleIds)
                .eq(Role::getStatus, UserConstants.NORMAL).eq(Role::getDelFlag, "0")).stream().map(Role::getRoleId).toList();
        if (enabled.isEmpty()) {
            return snapshot;
        }
        List<DataScope> scopes = baseMapper.selectList(Wrappers.<DataScope>lambdaQuery()
                .in(DataScope::getRoleId, enabled).eq(DataScope::getStatus, UserConstants.NORMAL));
        if (scopes.isEmpty()) {
            return snapshot;
        }
        Map<Long, List<DataScopeColumn>> children = loadColumns(scopes);
        List<Dept> departments = deptMapper.selectList(Wrappers.emptyWrapper());
        for (DataScope scope : scopes) {
            List<DataScopeColumn> scopeColumns = children.getOrDefault(scope.getId(), List.of());
            Map<Long, List<DataScopeColumn>> byPage = scopeColumns.stream()
                    .collect(Collectors.groupingBy(DataScopeColumn::getPageId, LinkedHashMap::new, Collectors.toList()));
            if (byPage.isEmpty()) {
                byPage.put(null, List.of());
            }
            for (Map.Entry<Long, List<DataScopeColumn>> entry : byPage.entrySet()) {
                DataScopePermissionBranch branch = new DataScopePermissionBranch();
                branch.setRoleId(scope.getRoleId());
                branch.setPageId(entry.getKey());
                branch.setUserId(userId);
                branch.setAllData(Constants.Dept.DATA_SCOPE_ALL.equals(scope.getDataScope()));
                branch.setSelfData(Constants.Dept.DATA_SCOPE_SELF.equals(scope.getDataScope()));
                Set<Long> roots = new LinkedHashSet<>();
                if (Constants.Dept.DATA_SCOPE_CUSTOM.equals(scope.getDataScope())) {
                    roots.addAll(scopeConvert.jsonToLongList(scope.getDeptIds()));
                } else if (user.getDeptId() != null) {
                    roots.add(user.getDeptId());
                }
                branch.getDeptIds().addAll(roots);
                if (Constants.Dept.DATA_SCOPE_DEPT_AND_CHILD.equals(scope.getDataScope())
                        || (Constants.Dept.DATA_SCOPE_CUSTOM.equals(scope.getDataScope())
                        && Boolean.TRUE.equals(scope.getIncludeChildren()))) {
                    for (Dept dept : departments) {
                        if (dept.getAncestors() != null && Arrays.stream(dept.getAncestors().split(","))
                                .anyMatch(ancestor -> roots.stream().anyMatch(id -> id.toString().equals(ancestor.trim())))) {
                            branch.getDeptIds().add(dept.getDeptId());
                        }
                    }
                }
                Set<String> deduplicated = new LinkedHashSet<>();
                for (DataScopeColumn column : entry.getValue()) {
                    if (!UserConstants.NORMAL.equals(column.getStatus())) {
                        throw new ServiceException("数据权限条件已停用，请重新配置规则");
                    }
                    String signature = column.getFieldCode() + "|" + column.getOperator() + "|"
                            + column.getValueType() + "|" + column.getValueContent();
                    if (deduplicated.add(signature)) {
                        DataPermissionConditionSnapshot condition = new DataPermissionConditionSnapshot();
                        condition.setPageId(column.getPageId());
                        condition.setColumnId(column.getColumnId());
                        condition.setFieldCode(column.getFieldCode());
                        condition.setDataType(column.getDataType());
                        condition.setOperator(column.getOperator());
                        condition.setValueType(column.getValueType());
                        condition.setValues(columnConvert.jsonToStringList(column.getValueContent()));
                        branch.getConditions().add(condition);
                    }
                }
                snapshot.getBranches().add(branch);
            }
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
        List<DataScope> scopes = baseMapper.selectList(Wrappers.<DataScope>lambdaQuery().eq(DataScope::getRoleId, roleId));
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
                .stream().collect(Collectors.toMap(Page::getPageId, page -> page));
        Map<Long, Column> columns = columnMapper.selectByIds(references.stream().map(DataScopeColumn::getColumnId).distinct().toList())
                .stream().collect(Collectors.toMap(Column::getColumnId, column -> column));
        for (DataScopeColumn reference : references) {
            Page page = pages.get(reference.getPageId());
            Column column = columns.get(reference.getColumnId());
            if (page == null || column == null || !Objects.equals(column.getPageId(), reference.getPageId())
                    || !Objects.equals(column.getColumnCode(), reference.getFieldCode())
                    || !Objects.equals(column.getDataType(), reference.getDataType())
                    || !Objects.equals(column.getDataSource(), reference.getDataSource())
                    || !"0".equals(column.getStatus()) || !"0".equals(page.getStatus())) {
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
     * @param ids 外部资源标识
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
        Set<Long> affectedRoles = emptied.stream().map(DataScope::getRoleId).collect(Collectors.toSet());
        List<DataScope> defaults = new ArrayList<>();
        if (!affectedRoles.isEmpty()) {
            List<DataScope> roleScopes = baseMapper.selectList(Wrappers.<DataScope>lambdaQuery()
                    .in(DataScope::getRoleId, affectedRoles));
            Set<Long> roleScopeIds = roleScopes.stream().map(DataScope::getId).collect(Collectors.toSet());
            Set<Long> scopesWithConditions = roleScopeIds.isEmpty() ? Set.of()
                    : columnScopeMapper.selectList(Wrappers.<DataScopeColumn>lambdaQuery()
                    .in(DataScopeColumn::getDataScopeId, roleScopeIds)).stream()
                    .map(DataScopeColumn::getDataScopeId).collect(Collectors.toSet());
            defaults = roleScopes.stream()
                    .filter(scope -> !scopesWithConditions.contains(scope.getId()))
                    .filter(scope -> UserConstants.NORMAL.equals(scope.getStatus()))
                    .toList();
        }
        Set<Long> disabledIds = new LinkedHashSet<>();
        List<DataScope> updates = new ArrayList<>();
        for (DataScope scope : emptied) {
            if (disabledIds.add(scope.getId())) {
                scope.setStatus("1");
                scope.setUpdateBy(SecurityUtils.getUsername());
                scope.setUpdateTime(new Date());
                updates.add(scope);
            }
        }
        for (DataScope scope : defaults) {
            if (disabledIds.add(scope.getId())) {
                scope.setStatus("1");
                scope.setUpdateBy(SecurityUtils.getUsername());
                scope.setUpdateTime(new Date());
                updates.add(scope);
            }
        }
        if (!updates.isEmpty()) {
            baseMapper.batchUpdate(updates);
        }
    }

}

