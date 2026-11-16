package com.hk.common.core.trace;

import com.hk.common.core.constant.RequestHeaderConstants;
import jakarta.servlet.DispatcherType;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证请求入口、异常退出和异步重新分派的链路编号一致性。
 *
 * @author hk
 * @date 2026-11-10 16:00:00
 */
class TraceIdFilterTest {

    /**
     * 接受内部编号，响应返回相同编号，异常退出后恢复原线程编号。
     *
     * @throws Exception 过滤失败时抛出
     */
    @Test
    void forwardsHeaderAndRestoresContextOnException() throws Exception {
        String incoming = TraceContext.generate();
        String previous = TraceContext.generate();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(RequestHeaderConstants.TRACE_ID_HEADER, incoming);
        MockHttpServletResponse response = new MockHttpServletResponse();
        try (TraceContext.Scope ignored = TraceContext.open(previous)) {
            assertThrows(IllegalStateException.class, () -> new TraceIdFilter().doFilter(request, response, (req, res) -> {
                assertEquals(incoming, TraceContext.current());
                throw new IllegalStateException("测试异常");
            }));
            assertEquals(incoming, response.getHeader(RequestHeaderConstants.TRACE_ID_HEADER));
            assertEquals(previous, TraceContext.current());
        }
    }

    /**
     * 缺失或非法编号生成新值，异步和异常重新分派都复用同一编号。
     *
     * @throws Exception 过滤失败时抛出
     */
    @Test
    void reusesGeneratedIdAcrossDispatches() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(RequestHeaderConstants.TRACE_ID_HEADER, "invalid");
        MockHttpServletResponse response = new MockHttpServletResponse();
        TraceIdFilter filter = new TraceIdFilter();
        filter.doFilter(request, response, (req, res) -> assertTrue(TraceContext.isValid(TraceContext.current())));
        String id = response.getHeader(RequestHeaderConstants.TRACE_ID_HEADER);
        for (DispatcherType type : new DispatcherType[]{DispatcherType.ASYNC, DispatcherType.ERROR}) {
            request.setDispatcherType(type);
            filter.doFilter(request, response, (req, res) -> assertEquals(id, TraceContext.current()));
        }
        assertNull(MDC.get(TraceContext.TRACE_ID));
    }
}
