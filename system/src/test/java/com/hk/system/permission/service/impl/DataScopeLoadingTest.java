package com.hk.system.permission.service.impl;

import com.hk.common.security.permission.model.DataScopePermission;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.organization.domain.Dept;
import com.hk.system.organization.mapper.DeptMapper;
import com.hk.system.permission.convert.DataScopeConvert;
import com.hk.system.permission.convert.DataScopeColumnConvert;
import com.hk.system.permission.domain.DataScope;
import com.hk.system.permission.domain.DataScopeColumn;
import com.hk.system.permission.enums.DeptDataScope;
import com.hk.system.permission.mapper.DataScopeColumnMapper;
import com.hk.system.permission.mapper.DataScopeMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 验证部门后代索引只构建一次，完整保留多规则分支及异常配置语义。
 *
 * @author hk
 * @date 2026-11-04 16:20:00
 */
class DataScopeLoadingTest {

    /**
     * 未配置规则时返回空分支，不构造虚拟授权，也不加载部门和字段条件。
     */
    @Test
    void returnsEmptySnapshotWithoutConfiguredRules() {
        DataScopeMapper scopes = mock(DataScopeMapper.class);
        DataScopeColumnMapper columns = mock(DataScopeColumnMapper.class);
        DeptMapper departments = mock(DeptMapper.class);
        when(scopes.selectList(any())).thenReturn(List.of());
        DataScopeServiceImpl service = new DataScopeServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", scopes);
        ReflectionTestUtils.setField(service, "columnScopeMapper", columns);
        ReflectionTestUtils.setField(service, "deptMapper", departments);
        UserVO user = new UserVO();
        user.setId(2L);

        DataScopePermission snapshot = service.getDataScope(user, List.of(11L));

        assertEquals(2L, snapshot.getUserId());
        assertEquals(DataScopePermission.CURRENT_FORMAT_VERSION, snapshot.getFormatVersion());
        assertTrue(snapshot.getBranches().isEmpty());
        assertNull(snapshot.getConfigurationError());
        verifyNoInteractions(columns, departments);
    }

    /**
     * 登录阶段按页面归集并去重字段条件，不拆散同一主规则的部门范围。
     */
    @Test
    void indexesFieldConditionsByPageWhenLoadingSnapshot() {
        DataScopeMapper scopes = mock(DataScopeMapper.class);
        DataScopeColumnMapper columns = mock(DataScopeColumnMapper.class);
        DataScopeColumnConvert convert = mock(DataScopeColumnConvert.class);
        when(scopes.selectList(any())).thenReturn(List.of(scope(1L, DeptDataScope.ALL)));
        DataScopeColumn first = column(10L);
        DataScopeColumn second = column(20L);
        when(columns.selectList(any())).thenReturn(List.of(first, second, column(10L)));
        when(convert.jsonToStringList("[\"0\"]")).thenReturn(List.of("0"));
        DataScopeServiceImpl service = new DataScopeServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", scopes);
        ReflectionTestUtils.setField(service, "columnScopeMapper", columns);
        ReflectionTestUtils.setField(service, "columnConvert", convert);
        UserVO user = new UserVO();
        user.setId(2L);

        DataScopePermission snapshot = service.getDataScope(user, List.of(11L));

        assertNull(snapshot.getConfigurationError());
        assertEquals(2L, snapshot.getUserId());
        assertEquals(DataScopePermission.CURRENT_FORMAT_VERSION, snapshot.getFormatVersion());
        assertEquals(1, snapshot.getBranches().size());
        var branch = snapshot.getBranches().get(0);
        assertTrue(branch.isAllData());
        assertEquals(Set.of(10L, 20L), branch.getPageConditions().keySet());
        assertEquals(1, branch.getConditions(10L).size());
        assertEquals(1, branch.getConditions(20L).size());
        assertTrue(branch.getConditions(30L).isEmpty());
        assertEquals("status", branch.getConditions(10L).get(0).getFieldCode());
        verify(columns, times(1)).selectList(any());
    }

    /**
     * 多个根部门的重叠后代被去重，各主规则仍保持独立授权分支。
     */
    @Test
    void sharesAncestorIndexAcrossRulesAndDeduplicatesDescendants() {
        DataScopeMapper scopes = mock(DataScopeMapper.class);
        DataScopeColumnMapper columns = mock(DataScopeColumnMapper.class);
        DeptMapper departments = mock(DeptMapper.class);
        DataScopeConvert convert = mock(DataScopeConvert.class);
        DataScope custom = scope(1L, DeptDataScope.CUSTOM);
        custom.setDeptIds("[10,20]");
        custom.setIncludeChildren(true);
        DataScope own = scope(2L, DeptDataScope.DEPT_AND_CHILD);
        when(scopes.selectList(any())).thenReturn(List.of(custom, own));
        when(convert.jsonToLongList("[10,20]")).thenReturn(List.of(10L, 20L));
        Dept child = spy(department(30L, "0, 10,20"));
        Dept unrelated = department(50L, "0,1");
        when(departments.selectList(any())).thenReturn(List.of(department(10L, "0"), department(20L, "0,10"),
                child, unrelated, department(60L, null)));
        DataScopeServiceImpl service = new DataScopeServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", scopes);
        ReflectionTestUtils.setField(service, "columnScopeMapper", columns);
        ReflectionTestUtils.setField(service, "deptMapper", departments);
        ReflectionTestUtils.setField(service, "scopeConvert", convert);
        UserVO user = new UserVO();
        user.setId(2L);
        user.setDeptId(20L);
        DataScopePermission permission = service.getDataScope(user, List.of(11L, 12L));
        assertNull(permission.getConfigurationError());
        assertEquals(2, permission.getBranches().size());
        assertEquals(Set.of(10L, 20L, 30L), permission.getBranches().get(0).getDeptIds());
        assertEquals(Set.of(20L, 30L), permission.getBranches().get(1).getDeptIds());
        verify(departments, times(1)).selectList(any());
        verify(child, times(1)).getAncestors();
        service.getDataScope(user, List.of(11L, 12L));
        verify(departments, times(2)).selectList(any());
    }

    /**
     * 不展开后代的部门规则不会查询部门表；非法规则仍写入错误快照。
     */
    @Test
    void skipsDepartmentQueryWithoutExpansionAndPreservesErrors() {
        DataScopeMapper scopes = mock(DataScopeMapper.class);
        DeptMapper departments = mock(DeptMapper.class);
        DataScopeServiceImpl service = new DataScopeServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", scopes);
        ReflectionTestUtils.setField(service, "deptMapper", departments);
        ReflectionTestUtils.setField(service, "columnScopeMapper", mock(DataScopeColumnMapper.class));
        UserVO user = new UserVO();
        user.setId(2L);
        user.setDeptId(20L);
        when(scopes.selectList(any())).thenReturn(List.of(scope(1L, DeptDataScope.DEPT)));
        assertEquals(Set.of(20L), service.getDataScope(user, List.of(11L)).getBranches().get(0).getDeptIds());
        DataScope invalid = scope(2L, DeptDataScope.DEPT);
        invalid.setDataScope("invalid");
        when(scopes.selectList(any())).thenReturn(List.of(invalid));
        DataScopePermission permission = service.getDataScope(user, List.of(11L));
        assertTrue(permission.getBranches().isEmpty());
        assertEquals("数据权限部门范围无效，请重新配置规则", permission.getConfigurationError());
        verify(departments, never()).selectList(any());
    }

    /**
     * 创建带指定部门范围的主权限规则。
     *
     * @param id 规则主键
     * @param range 部门权限范围
     * @return 主权限规则
     */
    private DataScope scope(Long id, DeptDataScope range) {
        DataScope scope = new DataScope();
        scope.setId(id);
        scope.setRoleId(id + 10L);
        scope.setDataScope(range.getCode());
        scope.setStatus("0");
        return scope;
    }

    /**
     * 构造同一主规则在不同页面的有效字段条件。
     *
     * @param pageId 页面标识
     * @return 页面字段条件
     */
    private DataScopeColumn column(Long pageId) {
        DataScopeColumn column = new DataScopeColumn();
        column.setDataScopeId(1L);
        column.setPageId(pageId);
        column.setFieldCode("status");
        column.setDataType("ENUM");
        column.setOperator("EQ");
        column.setValueType("FIXED");
        column.setValueContent("[\"0\"]");
        column.setStatus("0");
        return column;
    }

    /**
     * 创建部门和祖先路径数据。
     *
     * @param id 部门主键
     * @param ancestors 祖先路径
     * @return 部门数据
     */
    private Dept department(Long id, String ancestors) {
        Dept department = new Dept();
        department.setId(id);
        department.setAncestors(ancestors);
        return department;
    }
}
