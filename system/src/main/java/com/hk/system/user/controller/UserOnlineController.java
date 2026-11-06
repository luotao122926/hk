package com.hk.system.user.controller;

import com.hk.common.core.constant.CacheConstants;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.redis.service.RedisService;
import com.hk.system.api.model.LoginUser;
import com.hk.system.user.convert.UserOnlineConvert;
import com.hk.system.user.domain.UserOnline;
import com.hk.system.user.domain.dto.UserOnlineDTO;
import com.hk.system.user.service.IUserOnlineService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 在线用户监控
 *
 * @author hk
 */
@RestController
@RequestMapping("/online")
public class UserOnlineController extends BaseController {

    @Resource
    private IUserOnlineService userOnlineService;

    @Resource
    private UserOnlineConvert userOnlineConvert;

    @Resource
    private RedisService redisService;

    /**
     * 查询当前在线用户列表。
     *
     * @param query 在线用户查询条件
     * @return 在线用户分页数据
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody UserOnlineDTO query) {
        Collection<String> keys = redisService.keys(CacheConstants.LOGIN_TOKEN_KEY + "*");
        List<UserOnline> userOnlineList = new ArrayList<>();
        for (String key : keys) {
            LoginUser user = redisService.getCacheObject(key);
            if (StringUtils.isNotEmpty(query.getIpaddr()) && StringUtils.isNotEmpty(query.getUserName())) {
                userOnlineList.add(userOnlineService.selectOnlineByInfo(query.getIpaddr(), query.getUserName(), user));
            } else if (StringUtils.isNotEmpty(query.getIpaddr())) {
                userOnlineList.add(userOnlineService.selectOnlineByIpaddr(query.getIpaddr(), user));
            } else if (StringUtils.isNotEmpty(query.getUserName())) {
                userOnlineList.add(userOnlineService.selectOnlineByUserName(query.getUserName(), user));
            } else {
                userOnlineList.add(userOnlineService.loginUserToUserOnline(user));
            }
        }
        Collections.reverse(userOnlineList);
        userOnlineList.removeAll(Collections.singleton(null));
        return getDataTable(userOnlineList, userOnlineConvert.toVoList(userOnlineList));
    }

    /**
     * 强退用户
     */
    @Log(title = "在线用户", businessType = BusinessType.FORCE)
    @DeleteMapping("/forceLogout/{tokenId}")
    public AjaxResult<?> forceLogout(@PathVariable String tokenId) {
        redisService.deleteObject(CacheConstants.LOGIN_TOKEN_KEY + tokenId);
        return success();
    }
}
