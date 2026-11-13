package com.hk.system.log.controller;

import com.hk.common.core.constant.CacheConstants;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.redis.service.RedisService;
import com.hk.common.security.web.annotation.ApiWhitelist;
import com.hk.system.api.log.domain.dto.LoginInfoDTO;
import com.hk.system.api.log.domain.vo.LoginInfoVO;
import com.hk.system.log.service.ILoginInfoService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统访问记录
 *
 * @author hk
 * @date 2026-11-02 10:30:00
 */
@RestController
@RequestMapping("/loginInfo")
public class LoginInfoController extends BaseController {

    @Resource
    private ILoginInfoService loginInfoService;

    @Resource
    private RedisService redisService;

    /**
     * 分页查询当前页面字段值权限范围内的登录日志。
     *
     * @param query 登录日志查询条件
     * @return 登录日志分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody LoginInfoDTO query) {
        startPage();
        List<LoginInfoVO> list = loginInfoService.selectLoginInfoList(query);
        return getDataTable(list);
    }

    /**
     * 批量删除登录日志。
     *
     * @param infoIds 登录日志标识集合
     * @return 删除结果
     */
    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{infoIds}")
    public AjaxResult<?> remove(@PathVariable Long[] infoIds) {
        return toAjax(loginInfoService.removeBatchByIds(List.of(infoIds)));
    }

    /**
     * 清空登录日志。
     *
     * @return 清空结果
     */
    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/clean")
    public AjaxResult<?> clean() {
        loginInfoService.cleanLoginInfo();
        return success();
    }

    /**
     * 清除指定账号的密码错误次数。
     *
     * @param userName 用户账号
     * @return 解锁结果
     */
    @Log(title = "账户解锁", businessType = BusinessType.OTHER)
    @GetMapping("/unlock/{userName}")
    public AjaxResult<?> unlock(@PathVariable String userName) {
        redisService.deleteObject(CacheConstants.PWD_ERR_CNT_KEY + userName);
        return success();
    }

    /**
     * 接收认证服务的登录记录并保存审计字段。
     *
     * @param request 登录记录数据
     * @return 保存结果
     */
    @ApiWhitelist
    @PostMapping("/add")
    public AjaxResult<?> add(@RequestBody LoginInfoDTO request) {
        return toAjax(loginInfoService.saveLoginInfo(request));
    }
}
