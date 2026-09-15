package com.xxl.job.admin.framework.web.error;

import com.xxl.job.admin.business.scheduler.exception.XxlJobException;
import com.hk.common.core.web.domain.AjaxResult;
import com.xxl.tool.json.GsonTool;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;

/**
 * Job 管理端统一异常解析器，将异常转换为 HK 标准 JSON 响应。
 */
@Component
public class WebHandlerExceptionResolver implements HandlerExceptionResolver {

	private static transient Logger logger = LoggerFactory.getLogger(WebHandlerExceptionResolver.class);

	@Override
	public ModelAndView resolveException(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {

		if (!(ex instanceof XxlJobException)) {
			logger.error("WebExceptionResolver:{}", ex);
		}

		// Job 管理端已是纯 JSON API，所有异常统一返回 HK 响应对象，不再渲染 Freemarker 错误页。
		ModelAndView mv = new ModelAndView();
		try {
			String errorMsg = GsonTool.toJson(AjaxResult.fail(ex.getMessage() == null ? ex.toString() : ex.getMessage()));
			response.setStatus(HttpServletResponse.SC_OK);
			response.setContentType("application/json;charset=UTF-8");
			response.getWriter().println(errorMsg);
		} catch (IOException e) {
			logger.error(e.getMessage(), e);
		}
		return mv;

	}
	
}
