package com.hk.workflow.remote;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.system.api.RemoteUserService;
import com.hk.system.api.organization.domain.dto.WorkflowOrganizationQuery;
import com.hk.system.api.organization.domain.vo.WorkflowOrganizationUserVO;
import com.hk.workflow.domain.assignee.OrganizationDirectoryPort;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 通过系统服务 Feign 接口读取工作流组织目录。
 *
 * @author hk
 */
@Component
public class SystemOrganizationDirectoryAdapter implements OrganizationDirectoryPort {

    private final RemoteUserService remoteUserService;

    /**
     * 创建系统组织目录适配器。
     *
     * @param remoteUserService 系统用户远程服务
     */
    public SystemOrganizationDirectoryAdapter(RemoteUserService remoteUserService) {
        this.remoteUserService = remoteUserService;
    }

    /**
     * 解析工作流核心规则需要的有效人员。
     *
     * @param query 组织目录查询
     * @return 有效人员列表
     */
    @Override
    public List<OrganizationUser> resolve(OrganizationQuery query) {
        WorkflowOrganizationQuery request = new WorkflowOrganizationQuery(query.queryType(), query.userIds(),
                query.roleIds(), query.postIds(), query.departmentId(), query.userId(), query.levels(),
                query.includeDirectManager());
        AjaxResult<List<WorkflowOrganizationUserVO>> response = remoteUserService.resolveWorkflowOrganization(
                request, SecurityConstants.INNER);
        if (!AjaxResult.isSuccess(response) || response.getData() == null) {
            throw new ServiceException(response == null ? "系统组织目录不可用" : response.getMsg());
        }
        return response.getData().stream().map(value -> new OrganizationUser(value.getUserId(),
                value.getUserName(), value.getDisplayName(), value.getDepartmentId(), value.getDepartmentName())).toList();
    }
}
