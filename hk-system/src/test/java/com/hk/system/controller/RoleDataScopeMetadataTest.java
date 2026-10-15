package com.hk.system.controller;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.system.convert.ColumnConvert;
import com.hk.system.convert.PageConvert;
import com.hk.system.domain.Column;
import com.hk.system.domain.Page;
import com.hk.system.domain.Role;
import com.hk.system.mapper.ColumnMapper;
import com.hk.system.mapper.PageMapper;
import com.hk.system.mapper.RoleMapper;
import com.hk.system.mapper.RolePageMapper;
import com.hk.system.mapper.RoleColumnMapper;
import com.hk.system.service.IRoleService;
import com.hk.system.service.impl.DataScopeServiceImpl;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 角色数据权限元数据查询条件测试。
 *
 * @author hk
 * @date 2026-10-14 17:00:00
 */
class RoleDataScopeMetadataTest {

    /**
     * 初始化查询包装器解析字段所需的表元数据。
     */
    @BeforeAll
    static void initializeTableMetadata() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "data-scope-metadata-test");
        TableInfoHelper.initTableInfo(assistant, Page.class);
        TableInfoHelper.initTableInfo(assistant, Column.class);
    }

    /**
     * 被测控制器。
     */
    private RoleController controller;

    /**
     * 页面服务。
     */
    private PageMapper pageService;

    /**
     * 列服务。
     */
    private ColumnMapper columnService;

    /**
     * 页面授权查询。
     */
    private RolePageMapper rolePageMapper;

    /**
     * 列授权查询。
     */
    private RoleColumnMapper roleColumnMapper;

    /**
     * 装配元数据查询所需的依赖。
     */
    @BeforeEach
    void setUp() {
        controller = new RoleController();
        pageService = mock(PageMapper.class);
        columnService = mock(ColumnMapper.class);
        rolePageMapper = mock(RolePageMapper.class);
        roleColumnMapper = mock(RoleColumnMapper.class);
        RoleMapper roleMapper = mock(RoleMapper.class);
        when(roleMapper.selectById(2L)).thenReturn(new Role(2L));
        when(rolePageMapper.selectDataScopePageIds(2L)).thenReturn(List.of(10L, 20L));
        when(roleColumnMapper.selectDataScopeColumnIds(2L)).thenReturn(List.of(30L, 40L));
        DataScopeServiceImpl service = new DataScopeServiceImpl();
        PageConvert pageConvert = mock(PageConvert.class);
        ColumnConvert columnConvert = mock(ColumnConvert.class);
        ReflectionTestUtils.setField(service, "pageMapper", pageService);
        ReflectionTestUtils.setField(service, "columnMapper", columnService);
        ReflectionTestUtils.setField(service, "roleMapper", roleMapper);
        ReflectionTestUtils.setField(service, "rolePageMapper", rolePageMapper);
        ReflectionTestUtils.setField(service, "roleColumnMapper", roleColumnMapper);
        ReflectionTestUtils.setField(service, "pageConvert", pageConvert);
        ReflectionTestUtils.setField(service, "resourceColumnConvert", columnConvert);
        ReflectionTestUtils.setField(controller, "dataScopeService", service);
        ReflectionTestUtils.setField(controller, "roleService", mock(IRoleService.class));
        when(pageConvert.toVoList(any())).thenReturn(List.of());
        when(columnConvert.toVoList(any())).thenReturn(List.of());
    }

    /**
     * 验证页面与列只按角色授权限制，不依赖固定路由或字段清单。
     */
    @Test
    void queriesAuthorizedPagesAndColumnsWithoutRouteMapping() {
        Page itemPage = new Page();
        itemPage.setPageId(10L);
        itemPage.setPath("/custom/new-page");
        Page userPage = new Page();
        userPage.setPageId(20L);
        userPage.setPath("users");
        when(pageService.selectList(any(Wrapper.class))).thenReturn(List.of(itemPage, userPage));
        when(columnService.selectList(any(Wrapper.class))).thenReturn(List.of());

        Map<String, Object> result = controller.dataScopeMetadata(2L).getData();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Wrapper<Page>> pageCaptor = ArgumentCaptor.forClass(Wrapper.class);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Wrapper<Column>> columnCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(pageService).selectList(pageCaptor.capture());
        verify(columnService).selectList(columnCaptor.capture());
        verify(rolePageMapper).selectDataScopePageIds(2L);
        verify(roleColumnMapper).selectDataScopeColumnIds(2L);
        assertTrue(pageCaptor.getValue().getSqlSegment().contains("page_id IN"));
        assertTrue(columnCaptor.getValue().getSqlSegment().contains("column_id IN"));
        assertFalse(pageCaptor.getValue().getSqlSegment().contains("path IN"));
        assertTrue(pageCaptor.getValue().getSqlSegment().contains("status"));
        assertTrue(columnCaptor.getValue().getSqlSegment().contains("page_id IN"));
        assertFalse(columnCaptor.getValue().getSqlSegment().contains("column_code IN"));
        assertTrue(parameters(columnCaptor.getValue()).containsAll(List.of(10L, 20L)));
        assertTrue(parameters(columnCaptor.getValue()).containsAll(List.of(30L, 40L)));
        assertFalse(parameters(columnCaptor.getValue()).contains("DATA_INTERVAL"));
        assertFalse(result.containsKey("resources"));
    }

    /**
     * 验证没有匹配页面时不查询列，返回空元数据。
     */
    @Test
    void skipsColumnQueryWhenNoPagesMatch() {
        when(pageService.selectList(any(Wrapper.class))).thenReturn(List.of());

        Map<String, Object> result = controller.dataScopeMetadata(2L).getData();

        verify(columnService, never()).selectList(any(Wrapper.class));
        assertEquals(List.of(), result.get("columns"));
        assertFalse(result.containsKey("resources"));
    }

    /**
     * 验证角色没有页面授权时直接返回空选项，不能退回全量查询。
     */
    @Test
    void returnsEmptyMetadataWithoutRolePageGrants() {
        when(rolePageMapper.selectDataScopePageIds(2L)).thenReturn(List.of());
        Map<String, Object> result = controller.dataScopeMetadata(2L).getData();
        verify(pageService, never()).selectList(any(Wrapper.class));
        verify(columnService, never()).selectList(any(Wrapper.class));
        verify(roleColumnMapper, never()).selectDataScopeColumnIds(2L);
        assertFalse(result.containsKey("resources"));
    }

    /**
     * 验证只有页面授权且没有列授权时不查询全量列。
     */
    @Test
    void returnsPageWithoutColumnsWhenNoColumnGrantsExist() {
        Page page = new Page();
        page.setPageId(10L);
        page.setPath("items");
        when(pageService.selectList(any(Wrapper.class))).thenReturn(List.of(page));
        when(roleColumnMapper.selectDataScopeColumnIds(2L)).thenReturn(List.of());
        Map<String, Object> result = controller.dataScopeMetadata(2L).getData();
        verify(columnService, never()).selectList(any(Wrapper.class));
        assertFalse(result.containsKey("resources"));
        assertEquals(List.of(), result.get("columns"));
    }

    /**
     * 获取查询包装器已绑定的参数，用于校验条件是否下推。
     *
     * @param wrapper 查询包装器
     * @return 已绑定的参数值
     */
    private List<Object> parameters(Wrapper<?> wrapper) {
        return List.copyOf(((AbstractWrapper<?, ?, ?>) wrapper).getParamNameValuePairs().values());
    }
}
