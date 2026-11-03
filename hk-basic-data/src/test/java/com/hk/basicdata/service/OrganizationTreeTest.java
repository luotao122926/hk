package com.hk.basicdata.service;

import com.hk.basicdata.domain.dto.OrganizationDTO;
import com.hk.basicdata.domain.vo.OrganizationVO;
import com.hk.basicdata.mapper.OrganizationMapper;
import com.hk.basicdata.service.impl.OrganizationServiceImpl;
import com.hk.common.core.exception.ServiceException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 组织树多层级、筛选缺失父节点和异常数据回归测试。
 */
class OrganizationTreeTest {

    /** 验证多根、多层、编码大小写及无权限父节点不补查。 */
    @Test
    void buildsHierarchyFromOnlyReturnedRows() {
        OrganizationMapper mapper = mock(OrganizationMapper.class);
        TestService service = new TestService();
        ReflectionTestUtils.setField(service, "organizationMapper", mapper);
        OrganizationDTO query = new OrganizationDTO();
        OrganizationVO leaf = node("C", "b");
        OrganizationVO root = node("A", null);
        OrganizationVO child = node("B", "a");
        OrganizationVO orphan = node("D", "hidden");
        when(mapper.selectOrganizationList(query)).thenReturn(List.of(leaf, root, child, orphan));
        var result = service.selectOrganizationTree(query);
        assertEquals(List.of(root, orphan), result);
        assertEquals(List.of(child), root.getChildren());
        assertEquals(List.of(leaf), child.getChildren());
        assertTrue(leaf.getChildren().isEmpty());
        assertNull(child.getParent());
        verify(mapper).selectOrganizationList(query);
        verifyNoMoreInteractions(mapper);
    }

    /** 验证空结果和循环层级不会返回无法序列化的树。 */
    @Test
    void rejectsCyclesAndSupportsEmptyResults() {
        OrganizationMapper mapper = mock(OrganizationMapper.class);
        TestService service = new TestService();
        ReflectionTestUtils.setField(service, "organizationMapper", mapper);
        OrganizationDTO query = new OrganizationDTO();
        when(mapper.selectOrganizationList(query)).thenReturn(List.of());
        assertTrue(service.selectOrganizationTree(query).isEmpty());
        when(mapper.selectOrganizationList(query)).thenReturn(List.of(node("A", "B"), node("B", "A")));
        assertThrows(ServiceException.class, () -> service.selectOrganizationTree(query));
        when(mapper.selectOrganizationList(query)).thenReturn(List.of(node("A", "A")));
        assertThrows(ServiceException.class, () -> service.selectOrganizationTree(query));
    }

    /**
     * 创建树节点。
     *
     * @param code 组织编码
     * @param parent 上级组织编码
     * @return 组织节点
     */
    private OrganizationVO node(String code, String parent) {
        OrganizationVO node = new OrganizationVO();
        node.setOrgCode(code);
        node.setParentOrgCode(parent);
        return node;
    }

    /** 隔离树组装测试，权限 SQL 行为由现有集成测试覆盖。 */
    private static class TestService extends OrganizationServiceImpl {

        /**
         * 执行隔离测试的主查询。
         *
         * @param mapperType 主查询 Mapper
         * @param queryMethod 主查询方法
         * @param query 主查询回调
         * @param <R> 查询结果类型
         * @return 主查询结果
         */
        @Override
        protected <R> R queryWithDataPermission(Class<?> mapperType, String queryMethod, Supplier<R> query) {
            assertEquals(OrganizationMapper.class, mapperType);
            assertEquals("selectOrganizationList", queryMethod);
            return query.get();
        }
    }
}
