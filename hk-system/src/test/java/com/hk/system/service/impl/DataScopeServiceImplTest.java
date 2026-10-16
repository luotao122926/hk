package com.hk.system.service.impl;

import com.hk.common.core.enums.DeptDataScope;
import com.hk.common.core.exception.ServiceException;
import com.hk.system.api.domain.vo.UserVO;
import com.hk.system.convert.DataScopeColumnConvert;
import com.hk.system.convert.DataScopeConvert;
import com.hk.system.domain.Column;
import com.hk.system.domain.DataScope;
import com.hk.system.domain.DataScopeColumn;
import com.hk.system.domain.Page;
import com.hk.system.domain.Role;
import com.hk.system.domain.dto.DataScopeColumnDTO;
import com.hk.system.domain.dto.DataScopeDTO;
import com.hk.system.mapper.ColumnMapper;
import com.hk.system.mapper.DataScopeColumnMapper;
import com.hk.system.mapper.DataScopeMapper;
import com.hk.system.mapper.DeptMapper;
import com.hk.system.mapper.PageMapper;
import com.hk.system.mapper.RoleMapper;
import com.hk.system.mapper.RolePageMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 数据权限保存与外部资源删除的持久化顺序校验。
 *
 * @author hk
 * @date 2026-10-14 16:00:00
 */
class DataScopeServiceImplTest {

    /**
     * 被测业务服务。
     */
    private DataScopeServiceImpl service;

    /**
     * 主表映射。
     */
    private DataScopeMapper scopeMapper;

    /**
     * 条件表映射。
     */
    private DataScopeColumnMapper conditionMapper;

    /**
     * 角色映射。
     */
    private RoleMapper roleMapper;

    /**
     * 页面映射。
     */
    private PageMapper pageMapper;

    /**
     * 列映射。
     */
    private ColumnMapper columnMapper;

    /**
     * 准备隔离的服务依赖。
     */
    @BeforeEach
    void setUp() {
        service = new DataScopeServiceImpl();
        scopeMapper = mock(DataScopeMapper.class);
        conditionMapper = mock(DataScopeColumnMapper.class);
        roleMapper = mock(RoleMapper.class);
        pageMapper = mock(PageMapper.class);
        columnMapper = mock(ColumnMapper.class);
        ReflectionTestUtils.setField(service, "baseMapper", scopeMapper);
        ReflectionTestUtils.setField(service, "columnScopeMapper", conditionMapper);
        ReflectionTestUtils.setField(service, "roleMapper", roleMapper);
        RolePageMapper rolePageMapper = mock(RolePageMapper.class);
        when(rolePageMapper.selectDataScopePageIds(2L)).thenReturn(List.of(10L));
        ReflectionTestUtils.setField(service, "rolePageMapper", rolePageMapper);
        ReflectionTestUtils.setField(service, "pageMapper", pageMapper);
        ReflectionTestUtils.setField(service, "columnMapper", columnMapper);
        ReflectionTestUtils.setField(service, "deptMapper", mock(DeptMapper.class));
    }

    /**
     * 仅有页面授权、没有列展示授权时仍可保存字段条件，先回填主键再写入子表。
     */
    @Test
    void savesPageConditionsWithoutColumnDisplayGrants() {
        Role role = new Role();
        role.setRoleId(2L);
        when(roleMapper.selectOne(any())).thenReturn(role);
        Page page = new Page();
        page.setPageId(10L);
        page.setPath("custom/arbitrary-page");
        page.setStatus("0");
        when(pageMapper.selectByIds(any())).thenReturn(List.of(page));
        Column column = new Column();
        column.setColumnId(20L);
        column.setPageId(10L);
        column.setColumnCode("customBusinessStatus");
        column.setDataType("STRING");
        column.setStatus("0");
        when(columnMapper.selectList(any())).thenReturn(List.of(column));
        when(scopeMapper.selectList(any())).thenReturn(List.of());

        DataScopeDTO request = new DataScopeDTO();
        request.setScopeName("物料已发布");
        request.setDataScope(DeptDataScope.ALL.getCode());
        DataScopeColumnDTO condition = new DataScopeColumnDTO();
        condition.setPageId(10L);
        condition.setColumnId(20L);
        condition.setOperator("EQ");
        condition.setValueContent(List.of("0"));
        request.setColumns(List.of(condition));
        DataScope scope = new DataScope();
        DataScopeColumn storedCondition = new DataScopeColumn();
        DataScopeConvert scopeConvert = mock(DataScopeConvert.class);
        DataScopeColumnConvert columnConvert = mock(DataScopeColumnConvert.class);
        when(scopeConvert.toEntity(request)).thenReturn(scope);
        when(columnConvert.toEntity(condition)).thenReturn(storedCondition);
        ReflectionTestUtils.setField(service, "scopeConvert", scopeConvert);
        ReflectionTestUtils.setField(service, "columnConvert", columnConvert);

        doAnswer(invocation -> {
            List<DataScope> scopes = invocation.getArgument(0);
            scopes.get(0).setId(42L);
            return 1;
        }).when(scopeMapper).batchInsert(any());

        assertEquals(1, service.replaceRoleDataScope(2L, List.of(request)));
        InOrder writes = inOrder(scopeMapper, conditionMapper);
        writes.verify(scopeMapper).batchInsert(any());
        writes.verify(conditionMapper).batchInsert(any());
        ArgumentCaptor<Collection<DataScopeColumn>> conditions = ArgumentCaptor.forClass(Collection.class);
        verify(conditionMapper).batchInsert(conditions.capture());
        assertEquals(42L, conditions.getValue().iterator().next().getDataScopeId());
    }

    /**
     * 手工提交未授权页面或列时，在删除原规则前拒绝保存。
     */
    @Test
    void rejectsUnauthorizedConditionsBeforeReplacingRules() {
        when(roleMapper.selectOne(any())).thenReturn(new Role(2L));
        Page page = new Page();
        page.setPageId(10L);
        page.setPath("items");
        page.setStatus("0");
        when(pageMapper.selectByIds(any())).thenReturn(List.of(page));
        DataScopeDTO request = new DataScopeDTO();
        request.setScopeName("未授权条件");
        request.setDataScope(DeptDataScope.ALL.getCode());
        DataScopeColumnDTO condition = new DataScopeColumnDTO();
        condition.setPageId(10L);
        condition.setColumnId(100L);
        request.setColumns(List.of(condition));
        ServiceException error = assertThrows(ServiceException.class,
                () -> service.replaceRoleDataScope(2L, List.of(request)));
        assertTrue(error.getMessage().contains("已授权"));
        verify(scopeMapper, never()).delete(any());
        verify(scopeMapper, never()).batchInsert(any());
    }

    /**
     * 无页面和列授权时仍允许只保存本人范围主规则，不生成子表条件。
     */
    @Test
    void savesDepartmentOnlyRuleWithoutResourceGrants() {
        when(roleMapper.selectOne(any())).thenReturn(new Role(3L));
        DataScopeDTO request = new DataScopeDTO();
        request.setScopeName("本人数据");
        request.setDataScope(DeptDataScope.SELF.getCode());
        DataScopeConvert convert = mock(DataScopeConvert.class);
        when(convert.toEntity(request)).thenReturn(new DataScope());
        ReflectionTestUtils.setField(service, "scopeConvert", convert);
        doAnswer(invocation -> {
            List<DataScope> scopes = invocation.getArgument(0);
            scopes.get(0).setId(42L);
            return 1;
        }).when(scopeMapper).batchInsert(any());

        assertEquals(1, service.replaceRoleDataScope(3L, List.of(request)));
        verify(pageMapper, never()).selectByIds(any());
        verify(columnMapper, never()).selectList(any());
        verify(conditionMapper, never()).batchInsert(any());
    }

    /**
     * 删除最后一个页面引用时仅停用被清空规则，不修改同角色其他独立的部门规则。
     */
    @Test
    void removingLastPageConditionDisablesOnlyTheAffectedRule() {
        DataScopeColumn condition = new DataScopeColumn();
        condition.setId(11L);
        condition.setDataScopeId(21L);
        condition.setPageId(31L);
        when(conditionMapper.selectList(any())).thenReturn(List.of(condition), List.of(), List.of());
        DataScope scoped = scope(21L, 41L);
        DataScope defaultRule = scope(22L, 41L);
        when(scopeMapper.selectByIds(any())).thenReturn(List.of(scoped));
        when(scopeMapper.selectList(any())).thenReturn(List.of(scoped, defaultRule));

        service.removePageReferences(new Long[]{31L});

        InOrder deletion = inOrder(conditionMapper, scopeMapper);
        deletion.verify(conditionMapper).deleteByIds(any());
        deletion.verify(scopeMapper).batchUpdate(any());
        ArgumentCaptor<Collection<DataScope>> updated = ArgumentCaptor.forClass(Collection.class);
        verify(scopeMapper).batchUpdate(updated.capture());
        assertEquals(Set.of(21L), updated.getValue().stream().map(DataScope::getId).collect(java.util.stream.Collectors.toSet()));
        assertEquals("0", defaultRule.getStatus());
        assertTrue(updated.getValue().stream().allMatch(rule -> "1".equals(rule.getStatus())));
    }

    /**
     * 删除角色时，先删除从表再删除主表。
     */
    @Test
    void deletingRoleRemovesConditionsBeforeScopes() {
        when(scopeMapper.selectList(any())).thenReturn(List.of(scope(21L, 41L)));

        service.deleteByRoleId(41L);

        InOrder deletion = inOrder(conditionMapper, scopeMapper);
        deletion.verify(conditionMapper).delete(any());
        deletion.verify(scopeMapper).deleteByIds(any());
    }

    /**
     * 登录按主规则保存完整范围与各页面条件，字段相同但页面不同的条件不能被去重。
     */
    @Test
    void loadsLoginConditionsGroupedByPage() {
        UserVO user = new UserVO();
        user.setUserId(99L);
        DataScope scope = scope(42L, 2L);
        scope.setDataScope(DeptDataScope.ALL.getCode());
        when(scopeMapper.selectList(any())).thenReturn(List.of(scope));
        DataScopeColumn first = new DataScopeColumn();
        first.setDataScopeId(42L);
        first.setPageId(10L);
        first.setFieldCode("status");
        first.setStatus("0");
        first.setValueContent("[\"0\"]");
        DataScopeColumn second = new DataScopeColumn();
        second.setDataScopeId(42L);
        second.setPageId(30L);
        second.setFieldCode("status");
        second.setStatus("0");
        second.setValueContent("[\"1\"]");
        when(conditionMapper.selectList(any())).thenReturn(List.of(first, second));
        DataScopeColumnConvert convert = mock(DataScopeColumnConvert.class);
        when(convert.jsonToStringList(first.getValueContent())).thenReturn(List.of("0"));
        when(convert.jsonToStringList(second.getValueContent())).thenReturn(List.of("1"));
        ReflectionTestUtils.setField(service, "columnConvert", convert);

        var snapshot = service.getDataScope(user, List.of(2L));

        assertEquals(1, snapshot.getBranches().size());
        assertTrue(snapshot.getBranches().get(0).isAllData());
        assertEquals(2, snapshot.getBranches().get(0).getConditions().size());
        assertEquals(10L, snapshot.getBranches().get(0).getConditions().get(0).getPageId());
        assertEquals(List.of("0"), snapshot.getBranches().get(0).getConditions().get(0).getValues());
        assertEquals(30L, snapshot.getBranches().get(0).getConditions().get(1).getPageId());
        assertEquals(List.of("1"), snapshot.getBranches().get(0).getConditions().get(1).getValues());
    }

    /**
     * 未配置启用规则时不查询部门和条件，也不要求用户先分配部门。
     */
    @Test
    void allowsUnfilteredDataWhenNoRulesAreConfigured() {
        UserVO user = new UserVO();
        user.setUserId(99L);
        when(scopeMapper.selectList(any())).thenReturn(List.of());

        var snapshot = service.getDataScope(user, List.of(2L));

        assertEquals(1, snapshot.getBranches().size());
        assertTrue(snapshot.getBranches().get(0).isAllData());
        assertNull(snapshot.getConfigurationError());
        verify(conditionMapper, never()).selectList(any());
        verify(roleMapper, never()).selectList(any());
    }

    /**
     * 没有角色时同样生成无需数据过滤的快照，避免空集合查询。
     */
    @Test
    void allowsUnfilteredDataWithoutRoles() {
        UserVO user = new UserVO();
        user.setUserId(99L);

        var snapshot = service.getDataScope(user, List.of());

        assertTrue(snapshot.getBranches().get(0).isAllData());
        verify(scopeMapper, never()).selectList(any());
    }

    /**
     * 已配置但缺少自定义部门的规则记录错误，清除部分授权且不阻断用户信息返回。
     */
    @Test
    void recordsInvalidCustomScopeWithoutThrowingDuringLogin() {
        UserVO user = new UserVO();
        user.setUserId(99L);
        DataScope valid = scope(41L, 2L);
        valid.setDataScope(DeptDataScope.ALL.getCode());
        DataScope invalid = scope(42L, 2L);
        invalid.setDataScope(DeptDataScope.CUSTOM.getCode());
        invalid.setDeptIds("[]");
        when(scopeMapper.selectList(any())).thenReturn(List.of(valid, invalid));
        DataScopeConvert convert = mock(DataScopeConvert.class);
        when(convert.jsonToLongList("[]")).thenReturn(List.of());
        ReflectionTestUtils.setField(service, "scopeConvert", convert);

        var snapshot = service.getDataScope(user, List.of(2L));

        assertTrue(snapshot.getBranches().isEmpty());
        assertEquals("自定义数据权限未配置部门，请重新配置规则", snapshot.getConfigurationError());
    }

    /**
     * 部门范围必须为有效编码，空值不能用于表达仅字段过滤。
     */
    @Test
    void rejectsMissingOrInvalidDepartmentScopeBeforeReplacingRules() {
        when(roleMapper.selectOne(any())).thenReturn(new Role(2L));
        for (String code : new String[]{null, "", "0", "6", "ALL"}) {
            DataScopeDTO request = new DataScopeDTO();
            request.setScopeName("无效部门范围");
            request.setDataScope(code);
            ServiceException error = assertThrows(ServiceException.class,
                    () -> service.replaceRoleDataScope(2L, List.of(request)));
            assertTrue(error.getMessage().contains("有效的数据范围"));
        }
        verify(scopeMapper, never()).delete(any());
        verify(scopeMapper, never()).batchInsert(any());
    }

    /**
     * 创建一条供持久化测试使用的角色权限。
     *
     * @param id 规则标识
     * @param roleId 角色标识
     * @return 权限实体
     */
    private DataScope scope(Long id, Long roleId) {
        DataScope scope = new DataScope();
        scope.setId(id);
        scope.setRoleId(roleId);
        scope.setStatus("0");
        return scope;
    }
}
