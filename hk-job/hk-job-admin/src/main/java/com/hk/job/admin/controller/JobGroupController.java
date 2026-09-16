package com.hk.job.admin.controller;

import com.hk.job.admin.model.JobGroup;
import com.hk.job.admin.model.JobRegistry;
import com.hk.job.admin.util.I18nUtil;
import com.hk.job.admin.mapper.JobGroupMapper;
import com.hk.job.admin.mapper.JobInfoMapper;
import com.hk.job.admin.mapper.JobRegistryMapper;
import com.hk.job.admin.util.XssUtil;
import com.hk.job.core.constant.Const;
import com.hk.job.core.constant.RegistTypeEnum;
import com.xxl.tool.core.CollectionTool;
import com.xxl.tool.core.StringTool;
import com.xxl.tool.http.HttpTool;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.core.web.controller.BaseController;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.*;

/**
 * 执行器组管理控制器。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@RestController
@RequestMapping("/jobgroup")
public class JobGroupController extends BaseController {

	@Resource
	public JobInfoMapper jobInfoMapper;
	@Resource
	public JobGroupMapper jobGroupMapper;
	@Resource
	private JobRegistryMapper jobRegistryMapper;

	@RequestMapping
	public AjaxResult<String> index(Model model) {
		return AjaxResult.ok("/hk/job/");
	}

	@RequestMapping({"/pageList", "/list"})
	@ResponseBody
	public TableDataInfo pageList(@RequestParam(required = false, defaultValue = "0") int offset,
													 @RequestParam(required = false, defaultValue = "10") int pagesize,
													 String appname,
													 String name) {

		// page query
		List<JobGroup> list = jobGroupMapper.pageList(offset, pagesize, appname, name);
		int list_count = jobGroupMapper.pageListCount(offset, pagesize, appname, name);

		// package result
		TableDataInfo tableDataInfo = new TableDataInfo(list, list_count);
		tableDataInfo.setCode(AjaxResult.SUCCESS);
		tableDataInfo.setMsg("查询成功");
		return tableDataInfo;
	}

	@RequestMapping("/insert")
	@ResponseBody
	public AjaxResult<String> insert(JobGroup jobGroup){

		// valid appname
		if (StringTool.isBlank(jobGroup.getAppname())) {
			return AjaxResult.fail((I18nUtil.getString("system_please_input")+"AppName") );
		}
		if (jobGroup.getAppname().length()<4 || jobGroup.getAppname().length()>64) {
			return AjaxResult.fail( "AppName " + I18nUtil.getString("system_length_limit") + "4~64");
		}
		if (XssUtil.hasXss(jobGroup.getAppname())) {
			return AjaxResult.fail( "AppName"+I18nUtil.getString("system_invalid") );
		}

		// valid title
		if (StringTool.isBlank(jobGroup.getName())) {
			return AjaxResult.fail((I18nUtil.getString("system_please_input") + I18nUtil.getString("jobgroup_field_title")) );
		}
		if (XssUtil.hasXss(jobGroup.getName())) {
			return AjaxResult.fail(I18nUtil.getString("jobgroup_field_title") + I18nUtil.getString("system_invalid"));
		}
		if (jobGroup.getAddressType() != 0) {

			// valid addressList
			if (StringTool.isBlank(jobGroup.getAddressList())) {
				return AjaxResult.fail( I18nUtil.getString("jobgroup_field_addressType_limit") );
			}
			if (XssUtil.hasXss(jobGroup.getAddressList())) {
				return AjaxResult.fail(I18nUtil.getString("jobgroup_field_registryList")+I18nUtil.getString("system_invalid") );
			}

			String[] addresss = jobGroup.getAddressList().split(",");
			for (String item: addresss) {
				if (StringTool.isBlank(item)) {
					return AjaxResult.fail( I18nUtil.getString("jobgroup_field_registryList_invalid") );
				}
                if (!(HttpTool.isHttp(item) || HttpTool.isHttps(item))) {
                    return AjaxResult.fail( I18nUtil.getString("jobgroup_field_registryList_invalid")+"[2]" );
                }
			}
		}

		// valid appname duplicate
		if (jobGroupMapper.loadByAppname(jobGroup.getAppname()) != null) {
			return AjaxResult.fail("AppName "+I18nUtil.getString("system_repeat"));
		}

		// process
		jobGroup.setUpdateTime(new Date());

		int ret = jobGroupMapper.save(jobGroup);
		return (ret>0)?AjaxResult.ok():AjaxResult.fail();
	}

	@RequestMapping("/update")
	@ResponseBody
	public AjaxResult<String> update(JobGroup jobGroup){

		// load existing, appname not allowed to change
		JobGroup exists = jobGroupMapper.load(jobGroup.getId());
		if (exists == null) {
			return AjaxResult.fail(I18nUtil.getString("system_opt_error"));
		}

		// valid title
		if (StringTool.isBlank(jobGroup.getName())) {
			return AjaxResult.fail((I18nUtil.getString("system_please_input") + I18nUtil.getString("jobgroup_field_title")) );
		}
		if (XssUtil.hasXss(jobGroup.getName())) {
			return AjaxResult.fail(I18nUtil.getString("jobgroup_field_title") + I18nUtil.getString("system_invalid"));
		}

		if (jobGroup.getAddressType() == 0) {
			// 0=自动注册
			List<String> registryList = findRegistryByAppName(jobGroup.getAppname());
			String addressListStr = null;
			if (CollectionTool.isNotEmpty(registryList)) {
				Collections.sort(registryList);
				addressListStr = String.join(",", registryList);
			}
			jobGroup.setAddressList(addressListStr);
		} else {
			// 1=手动录入

			// valid addressList
			if (StringTool.isBlank(jobGroup.getAddressList())) {
				return AjaxResult.fail( I18nUtil.getString("jobgroup_field_addressType_limit") );
			}
			if (XssUtil.hasXss(jobGroup.getAddressList())) {
				return AjaxResult.fail(I18nUtil.getString("jobgroup_field_registryList")+I18nUtil.getString("system_invalid") );
			}

			String[] addresss = jobGroup.getAddressList().split(",");
			for (String item: addresss) {
				if (StringTool.isBlank(item)) {
					return AjaxResult.fail(I18nUtil.getString("jobgroup_field_registryList_invalid") );
				}
                if (!(HttpTool.isHttp(item) || HttpTool.isHttps(item))) {
                    return AjaxResult.fail( I18nUtil.getString("jobgroup_field_registryList_invalid")+"[2]" );
                }
			}
		}

		// process
		jobGroup.setUpdateTime(new Date());

		int ret = jobGroupMapper.update(jobGroup);
		return (ret>0)?AjaxResult.ok():AjaxResult.fail();
	}

	private List<String> findRegistryByAppName(String appnameParam){
		HashMap<String, List<String>> appAddressMap = new HashMap<>();
		List<JobRegistry> list = jobRegistryMapper.findAll(Const.DEAD_TIMEOUT, new Date());
		if (CollectionTool.isNotEmpty(list)) {
			for (JobRegistry item: list) {
				if (!RegistTypeEnum.EXECUTOR.name().equals(item.getRegistryGroup())) {
					continue;
				}

				String appname = item.getRegistryKey();
                List<String> registryList = appAddressMap.computeIfAbsent(appname, k -> new ArrayList<>());

                if (!registryList.contains(item.getRegistryValue())) {
					registryList.add(item.getRegistryValue());
				}
			}
		}
		return appAddressMap.get(appnameParam);
	}

	@RequestMapping("/delete")
	@ResponseBody
	public AjaxResult<String> delete(@RequestParam("ids[]") List<Integer> ids){

		// parse id
		if (CollectionTool.isEmpty(ids) || ids.size()!=1) {
			return AjaxResult.fail(I18nUtil.getString("system_please_choose") + I18nUtil.getString("system_one") + I18nUtil.getString("system_data"));
		}
		int id = ids.get(0);

        // valid repeat operation
        JobGroup jobGroup = jobGroupMapper.load(id);
        if (jobGroup == null) {
            return AjaxResult.ok();
        }

		// whether exists job
		int count = jobInfoMapper.pageListCount(0, 10, id, -1,  null, null, null);
		if (count > 0) {
			return AjaxResult.fail( I18nUtil.getString("jobgroup_del_limit_0") );
		}

        // whether only exists one group
		List<JobGroup> allList = jobGroupMapper.findAll();
		if (allList.size() == 1) {
			return AjaxResult.fail( I18nUtil.getString("jobgroup_del_limit_1") );
		}

        // remove group
		int ret = jobGroupMapper.remove(id);
        // remove registry-data
        jobRegistryMapper.removeByRegistryGroupAndKey(RegistTypeEnum.EXECUTOR.name(), jobGroup.getAppname());
		return (ret>0)?AjaxResult.ok():AjaxResult.fail();
	}

	@RequestMapping("/loadById")
	@ResponseBody
	public AjaxResult<JobGroup> loadById(@RequestParam("id") int id){
		JobGroup jobGroup = jobGroupMapper.load(id);
		return jobGroup!=null?AjaxResult.ok(jobGroup):AjaxResult.fail();
	}

}
