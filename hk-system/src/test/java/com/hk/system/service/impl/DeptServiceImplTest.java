package com.hk.system.service.impl;

import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.system.domain.Dept;
import com.hk.system.mapper.DeptMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 部门空表初始化、父部门有效性及顶级名称唯一性校验。
 *
 * @author hk
 * @date 2026-10-15 17:07:00
 */
class DeptServiceImplTest {

    /**
     * 待验证的部门业务服务。
     */
    private DeptServiceImpl service;

    /**
     * 隔离的部门数据库操作。
     */
    private DeptMapper mapper;

    /**
     * 为每个用例创建独立服务及持久化依赖。
     */
    @BeforeEach
    void setUp() {
        service = new DeptServiceImpl();
        mapper = mock(DeptMapper.class);
        ReflectionTestUtils.setField(service, "deptMapper", mapper);
    }

    /**
     * 空表新增顶级部门不依赖父记录，并覆盖客户端传入的祖级路径。
     *
     * @param parentId 顶级父标识或未传父标识
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L})
    void insertsRootWithoutQueryingParent(Long parentId) {
        Dept dept = new Dept();
        dept.setParentId(parentId);
        dept.setAncestors("invalid");
        when(mapper.insert(dept)).thenReturn(1);

        assertEquals(1, service.insertDept(dept));
        assertEquals(UserConstants.DEPT_ROOT_ID, dept.getParentId());
        assertEquals("0", dept.getAncestors());
        verify(mapper, never()).selectById(any());
        verify(mapper).insert(dept);
    }

    /**
     * 有效子部门根据数据库父节点生成完整祖级路径。
     */
    @Test
    void insertsChildWithParentAncestors() {
        Dept parent = new Dept();
        parent.setDeptId(101L);
        parent.setStatus(UserConstants.DEPT_NORMAL);
        parent.setAncestors("0,100");
        when(mapper.selectById(101L)).thenReturn(parent);
        Dept child = new Dept();
        child.setParentId(101L);
        when(mapper.insert(child)).thenReturn(1);

        assertEquals(1, service.insertDept(child));
        assertEquals("0,100,101", child.getAncestors());
        verify(mapper).insert(child);
    }

    /**
     * 指定父节点不存在时返回业务提示，不能插入悬空子部门。
     */
    @Test
    void rejectsMissingParent() {
        Dept child = new Dept();
        child.setParentId(101L);

        ServiceException exception = assertThrows(ServiceException.class, () -> service.insertDept(child));

        assertEquals("上级部门不存在，请重新选择", exception.getMessage());
        verify(mapper, never()).insert(any(Dept.class));
    }

    /**
     * 父节点停用时继续禁止新增子部门。
     */
    @Test
    void rejectsDisabledParent() {
        Dept parent = new Dept();
        parent.setStatus(UserConstants.DEPT_DISABLE);
        when(mapper.selectById(101L)).thenReturn(parent);
        Dept child = new Dept();
        child.setParentId(101L);

        ServiceException exception = assertThrows(ServiceException.class, () -> service.insertDept(child));

        assertEquals("部门停用，不允许新增", exception.getMessage());
        verify(mapper, never()).insert(any(Dept.class));
    }

    /**
     * 未传父节点时按根节点校验同名部门，避免空条件漏过唯一性检查。
     */
    @Test
    void checksRootNameUniquenessWhenParentIsMissing() {
        Dept dept = new Dept();
        dept.setDeptName("总部");
        Dept existing = new Dept();
        existing.setDeptId(100L);
        when(mapper.checkDeptNameUnique("总部", UserConstants.DEPT_ROOT_ID)).thenReturn(existing);

        assertEquals(UserConstants.NOT_UNIQUE, service.checkDeptNameUnique(dept));
        assertEquals(UserConstants.DEPT_ROOT_ID, dept.getParentId());
        verify(mapper).checkDeptNameUnique("总部", UserConstants.DEPT_ROOT_ID);
    }
}
