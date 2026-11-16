package com.hk.common.security.permission;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.BaseQueryDTO;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.ServletRequestDataBinder;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证权限开关只能由后端设置，公共请求绑定不接受客户端关闭权限。
 *
 * @author hk
 * @date 2026-11-09 17:00:00
 */
class BaseQueryPermissionSwitchTest {

    /**
     * JSON 和表单不能打开跳过权限开关，后端设置仍然有效。
     */
    @Test
    void acceptsOnlyServerSidePermissionSwitch() {
        var mapper = JsonMapper.builder().build();
        var query = mapper.readValue("{\"skipDataPermission\":true,\"id\":123}", BaseQueryDTO.class);
        assertFalse(query.isSkipDataPermission());
        assertEquals(123L, query.getId());
        var binder = new ServletRequestDataBinder(query);
        new BaseController().initBinder(binder);
        var request = new MockHttpServletRequest();
        request.setParameter("skipDataPermission", "true");
        binder.bind(request);
        assertFalse(query.isSkipDataPermission());
        assertArrayEquals(new String[]{"skipDataPermission"}, binder.getBindingResult().getSuppressedFields());
        query.setSkipDataPermission(true);
        assertTrue(query.isSkipDataPermission());
        assertFalse(mapper.writeValueAsString(query).contains("skipDataPermission"));
    }
}
