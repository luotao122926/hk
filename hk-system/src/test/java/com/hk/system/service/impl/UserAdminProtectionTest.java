package com.hk.system.service.impl;

import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.exception.ServiceException;
import com.hk.system.domain.User;
import com.hk.system.mapper.UserRoleMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 超级管理员账号修改保护规则测试。
 *
 * @author hk
 * @date 2026-10-16 17:00:00
 */
class UserAdminProtectionTest {

    /**
     * 清理当前测试的登录身份，避免影响其他测试。
     */
    @AfterEach
    void clearIdentity() {
        SecurityContextHolder.remove();
    }

    /**
     * 超级管理员可以修改自身，普通用户和无登录身份的调用均不能修改超管。
     */
    @Test
    void onlyAdminCanModifyAdminAccount() {
        UserServiceImpl service = new UserServiceImpl();
        User admin = new User(1L);
        SecurityContextHolder.setUserId("1");
        assertDoesNotThrow(() -> service.checkUserAllowed(admin));
        SecurityContextHolder.setUserId("100");
        assertEquals("仅超级管理员可以修改超级管理员账号",
                assertThrows(ServiceException.class, () -> service.checkUserAllowed(admin)).getMessage());
        SecurityContextHolder.remove();
        assertThrows(ServiceException.class, () -> service.checkUserAllowed(admin));
    }

    /**
     * 普通用户账号仍由原有的数据权限规则控制，不受超管专属保护影响。
     */
    @Test
    void ordinaryTargetsRetainExistingBehavior() {
        UserServiceImpl service = new UserServiceImpl();
        SecurityContextHolder.setUserId("100");
        assertDoesNotThrow(() -> service.checkUserAllowed(new User(101L)));
        SecurityContextHolder.setUserId("1");
        assertDoesNotThrow(() -> service.checkUserAllowed(new User(101L)));
    }

    /**
     * 角色分配必须在删除或写入关系前校验操作者，防止绕过超管账号保护。
     */
    @Test
    void roleAssignmentChecksIdentityBeforeWriting() {
        UserServiceImpl service = new UserServiceImpl();
        UserRoleMapper mapper = mock(UserRoleMapper.class);
        ReflectionTestUtils.setField(service, "userRoleMapper", mapper);
        SecurityContextHolder.setUserId("100");
        assertThrows(ServiceException.class, () -> service.insertUserAuth(1L, new Long[]{1L}));
        verifyNoInteractions(mapper);
        SecurityContextHolder.setUserId("1");
        assertDoesNotThrow(() -> service.insertUserAuth(1L, new Long[]{1L}));
        verify(mapper).deleteUserRoleByUserId(1L);
        verify(mapper).batchUserRole(argThat(rows -> rows.size() == 1
                && rows.get(0).getUserId().equals(1L) && rows.get(0).getRoleId().equals(1L)));
    }
}
