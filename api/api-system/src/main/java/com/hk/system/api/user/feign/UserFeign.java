package com.hk.system.api.user.feign;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.constant.ServiceNameConstants;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.system.api.user.domain.dto.UserDTO;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.api.organization.domain.dto.WorkflowOrganizationQuery;
import com.hk.system.api.organization.domain.vo.WorkflowOrganizationUserVO;
import com.hk.system.api.model.LoginUser;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户远程调用契约。
 *
 * @author hk
 * @date 2026-11-06 10:46:19
 */
@FeignClient(contextId = "userFeign", value = ServiceNameConstants.SYSTEM_SERVICE)
public interface UserFeign {

    /**
     * 按工作流核心规则查询有效审批人。
     *
     * @param query  工作流组织目录查询条件
     * @param source 请求来源
     * @return 有效审批人列表
     */
    @PostMapping("/user/workflow-organization/resolve")
    AjaxResult<List<WorkflowOrganizationUserVO>> resolveWorkflowOrganization(
            @RequestBody WorkflowOrganizationQuery query,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 查询认证所需的基础账号信息，不加载角色、资源、数据权限及租户。
     *
     * @param username 用户名
     * @param source 内部请求来源
     * @return 用于账号状态和密码校验的基础信息
     */
    @GetMapping("/user/login-account/{username}")
    AjaxResult<UserVO> getLoginAccount(@PathVariable String username,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 密码校验成功后，查询用户及完整权限和租户上下文。
     *
     * @param username 用户名
     * @param source   请求来源
     * @return 登录用户、角色、资源、数据权限及租户上下文
     */
    @GetMapping("/user/info/{username}")
    AjaxResult<LoginUser> getUserInfo(@PathVariable String username, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 注册用户信息
     *
     * @param sysUser 用户信息
     * @param source  请求来源
     * @return 结果
     */
    @PostMapping("/user/register")
    AjaxResult<Boolean> registerUserInfo(@RequestBody UserDTO sysUser, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 记录用户登录IP地址和登录时间
     *
     * @param sysUser 用户信息
     * @param source  请求来源
     * @return 结果
     */
    @PutMapping("/user/recordlogin")
    AjaxResult<Boolean> recordUserLogin(@RequestBody UserDTO sysUser, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
