package com.hk.job.admin.controller;

import com.hk.job.admin.mapper.JobInfoMapper;
import com.hk.job.admin.mapper.JobLogGlueMapper;
import com.hk.job.admin.model.JobInfo;
import com.hk.job.admin.model.JobLogGlue;
import com.hk.job.admin.util.I18nUtil;
import com.hk.job.admin.util.XssUtil;
import com.hk.job.core.glue.GlueTypeEnum;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.controller.BaseController;
import com.xxl.tool.core.StringTool;
import com.xxl.tool.json.GsonTool;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 任务代码管理控制器。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@RestController
@RequestMapping("/jobcode")
public class JobCodeController extends BaseController {
	private static final Logger logger = LoggerFactory.getLogger(JobCodeController.class);
	
	@Resource
	private JobInfoMapper jobInfoMapper;
	@Resource
	private JobLogGlueMapper jobLogGlueMapper;

	@RequestMapping
	public AjaxResult<Map<String, Object>> index(HttpServletRequest request, Model model, @RequestParam("jobId") int jobId) {
		JobInfo jobInfo = jobInfoMapper.loadById(jobId);
		List<JobLogGlue> jobLogGlues = jobLogGlueMapper.findByJobId(jobId);

		if (jobInfo == null) {
			throw new RuntimeException(I18nUtil.getString("jobinfo_glue_jobid_invalid"));
		}
		if (GlueTypeEnum.BEAN == GlueTypeEnum.match(jobInfo.getGlueType())) {
			throw new RuntimeException(I18nUtil.getString("jobinfo_glue_gluetype_invalid"));
		}

		// Glue类型-字典
		model.addAttribute("GlueTypeEnum", GlueTypeEnum.values());

		model.addAttribute("jobInfo", jobInfo);
		model.addAttribute("jobLogGlues", jobLogGlues);
		return AjaxResult.ok(Map.of("jobInfo", jobInfo, "history", jobLogGlues));
	}
	
	@RequestMapping("/save")
	@ResponseBody
	public AjaxResult<String> save(HttpServletRequest request,
								 @RequestParam("id") int id,
								 @RequestParam("glueSource") String glueSource,
								 @RequestParam("glueRemark") String glueRemark) {

		// valid
		if (StringTool.isBlank(glueSource)) {
			return AjaxResult.fail( (I18nUtil.getString("system_please_input") + I18nUtil.getString("jobinfo_glue_source")) );
		}
		if (glueRemark==null) {
			return AjaxResult.fail( (I18nUtil.getString("system_please_input") + I18nUtil.getString("jobinfo_glue_remark")) );
		}
		if (glueRemark.length()<4 || glueRemark.length()>100) {
			return AjaxResult.fail(I18nUtil.getString("jobinfo_glue_remark") + I18nUtil.getString("system_length_limit") + " 4~100");
		}
		if (XssUtil.hasXss(glueRemark)) {
			return AjaxResult.fail(I18nUtil.getString("jobinfo_glue_remark") + I18nUtil.getString("system_invalid"));
		}
		JobInfo existsJobInfo = jobInfoMapper.loadById(id);
		if (existsJobInfo == null) {
			return AjaxResult.fail( I18nUtil.getString("jobinfo_glue_jobid_invalid"));
		}

		String operator = SecurityUtils.getUsername();

		// update new code
		existsJobInfo.setGlueSource(glueSource);
		existsJobInfo.setGlueRemark(glueRemark);
		existsJobInfo.setGlueUpdatetime(new Date());

		existsJobInfo.setUpdateTime(new Date());
		jobInfoMapper.update(existsJobInfo);

		// log old code
		JobLogGlue jobLogGlue = new JobLogGlue();
		jobLogGlue.setJobId(existsJobInfo.getId());
		jobLogGlue.setGlueType(existsJobInfo.getGlueType());
		jobLogGlue.setGlueSource(glueSource);
		jobLogGlue.setGlueRemark(glueRemark);

		jobLogGlue.setAddTime(new Date());
		jobLogGlue.setUpdateTime(new Date());
		jobLogGlueMapper.save(jobLogGlue);

		// remove code backup more than 30
		jobLogGlueMapper.removeOld(existsJobInfo.getId(), 30);

		// write operation log
		logger.info(">>>>>>>>>>> hk-job operation log: operator = {}, type = {}, content = {}",
				operator, "jobcode-update", GsonTool.toJson(jobLogGlue));
		return AjaxResult.ok();
	}

}
