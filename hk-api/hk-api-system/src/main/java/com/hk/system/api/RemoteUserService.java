package com.hk.system.api;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.constant.ServiceNameConstants;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.system.api.user.domain.dto.UserDTO;
import com.hk.system.api.organization.domain.dto.WorkflowOrganizationQuery;
import com.hk.system.api.organization.domain.vo.WorkflowOrganizationUserVO;
import com.hk.system.api.model.LoginUser;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户服务
 *
 * @author hk
 */
@FeignClient(contextId = "remoteUserService", value = ServiceNameConstants.SYSTEM_SERVICE)
public interface RemoteUserService {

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
     * 通过用户名查询用户信息
     *
     * @param username 用户名
     * @param source   请求来源
     * @return 结果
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
