package com.hk.workflow.domain.assignee;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.constant.WorkflowAssigneeConstants;
import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.core.enums.WorkflowNodeType;
import com.hk.workflow.core.model.ApprovalRuleDescriptor;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.enums.WorkflowOrganizationQueryType;

import java.lang.reflect.Array;
import java.util.*;

/**
 * 参数化的内置审批人规则实现。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
public final class CoreApprovalAssigneeRule implements ApprovalAssigneeRule {

    private static final Set<String> OPTIONAL_PARAMETERS = Set.of(
            WorkflowAssigneeConstants.DEPARTMENT_SCOPE, WorkflowAssigneeConstants.EMPTY_STRATEGY, WorkflowAssigneeConstants.INCLUDE_DIRECT_MANAGER,
            WorkflowAssigneeConstants.MIN_COUNT, WorkflowAssigneeConstants.MAX_COUNT, WorkflowAssigneeConstants.LEADER_LEVEL);
    private final ApprovalRuleDescriptor descriptor;
    private final OrganizationDirectoryPort organizationDirectory;

    /**
     * 创建内置审批规则。
     *
     * @param code                  稳定规则编码
     * @param name                  规则名称
     * @param parameterSchema       参数结构
     * @param organizationDirectory 组织目录端口
     */
    public CoreApprovalAssigneeRule(ApprovalRuleCode code, String name, Map<String, Object> parameterSchema,
                                    OrganizationDirectoryPort organizationDirectory) {
        this.descriptor = new ApprovalRuleDescriptor(code, name,
                Set.of(WorkflowNodeType.APPROVAL, WorkflowNodeType.COUNTERSIGN, WorkflowNodeType.CC), parameterSchema);
        this.organizationDirectory = organizationDirectory;
    }

    /**
     * 读取按申请人部门限定的筛选范围。
     *
     * @param application 工作流申请
     * @param values      规则参数
     * @return 筛选部门标识，未限定时为空
     */
    private static String scopedDepartment(WorkflowApplication application, Map<String, Object> values) {
        return WorkflowAssigneeConstants.APPLICANT_DEPARTMENT.equals(text(values.get(WorkflowAssigneeConstants.DEPARTMENT_SCOPE)))
                ? application.getApplicantDeptId() : null;
    }

    /**
     * 从申请人或业务字段解析部门来源。
     *
     * @param application 工作流申请
     * @param formData    业务数据快照
     * @param values      规则参数
     * @return 部门标识
     */
    private static String sourceDepartment(WorkflowApplication application, Map<String, Object> formData,
                                           Map<String, Object> values) {
        String source = text(values.get(WorkflowAssigneeConstants.SOURCE));
        if (source == null || WorkflowAssigneeConstants.APPLICANT_DEPARTMENT.equals(source) || WorkflowAssigneeConstants.APPLICANT.equals(source)) {
            return application.getApplicantDeptId();
        }
        String fieldKey = text(values.get(WorkflowAssigneeConstants.DEPARTMENT_FIELD_KEY));
        Object value = fieldKey == null ? formData.get(source) : formData.get(fieldKey);
        return text(value);
    }

    /**
     * 从申请人或业务字段解析用户来源。
     *
     * @param application 工作流申请
     * @param formData    业务数据快照
     * @param values      规则参数
     * @return 用户标识
     */
    private static String sourceUser(WorkflowApplication application, Map<String, Object> formData,
                                     Map<String, Object> values) {
        String source = text(values.get(WorkflowAssigneeConstants.SOURCE));
        if (source == null || WorkflowAssigneeConstants.APPLICANT.equals(source)) {
            return application.getApplicantId();
        }
        String fieldKey = text(values.get(WorkflowAssigneeConstants.USER_FIELD_KEY));
        Object value = fieldKey == null ? formData.get(source) : formData.get(fieldKey);
        return text(value);
    }

    /**
     * 将单值、数组或集合转换为用户标识集合。
     *
     * @param value 待转换值
     * @return 非空用户标识集合
     */
    private static List<String> strings(Object value) {
        if (value == null) {
            return List.of();
        }
        if (value instanceof Collection<?> collection) {
            return collection.stream().filter(Objects::nonNull).map(String::valueOf)
                    .filter(item -> !item.isBlank()).toList();
        }
        if (value.getClass().isArray()) {
            List<String> result = new ArrayList<>();
            for (int index = 0; index < Array.getLength(value); index++) {
                result.add(String.valueOf(Array.get(value, index)));
            }
            return result;
        }
        String valueText = String.valueOf(value);
        return valueText.isBlank() ? List.of() : List.of(valueText);
    }

    /**
     * 提取非空的文本参数。
     *
     * @param value 待转换值
     * @return 非空文本，无值时返回空
     */
    private static String text(Object value) {
        return value == null || String.valueOf(value).isBlank() ? null : String.valueOf(value);
    }

    /**
     * 读取整数配置，未提供时采用默认值。
     *
     * @param value        整数配置值
     * @param defaultValue 缺省值
     * @return 解析后的整数
     */
    private static int integer(Object value, int defaultValue) {
        return value == null ? defaultValue : Integer.parseInt(String.valueOf(value));
    }

    /**
     * 读取布尔配置，未提供时采用默认值。
     *
     * @param value        布尔配置值
     * @param defaultValue 缺省值
     * @return 解析后的布尔值
     */
    private static boolean booleanValue(Object value, boolean defaultValue) {
        return value == null ? defaultValue : Boolean.parseBoolean(String.valueOf(value));
    }

    /**
     * 判断规则参数是否包含有效值。
     *
     * @param value 参数值
     * @return 是否包含有效值
     */
    private static boolean hasValue(Object value) {
        if (value == null || value instanceof String text && text.isBlank()) {
            return false;
        }
        return !(value instanceof Collection<?> collection) || !collection.isEmpty();
    }

    /**
     * 按规则描述校验参数的基础类型。
     *
     * @param key          参数编码
     * @param expectedType 参数类型描述
     * @param value        参数值
     */
    private static void validateParameterType(String key, Object expectedType, Object value) {
        if (value == null) {
            return;
        }
        String type = String.valueOf(expectedType);
        boolean valid = switch (type) {
            case WorkflowAssigneeConstants.SCHEMA_STRING -> {
                yield value instanceof CharSequence;
            }
            case WorkflowAssigneeConstants.SCHEMA_STRING_ARRAY -> {
                yield value instanceof Collection<?> || value.getClass().isArray();
            }
            case WorkflowAssigneeConstants.SCHEMA_INTEGER -> {
                yield value instanceof Number || String.valueOf(value).matches("-?\\d+");
            }
            case WorkflowAssigneeConstants.SCHEMA_BOOLEAN -> {
                yield value instanceof Boolean
                        || Set.of("true", "false").contains(String.valueOf(value).toLowerCase());
            }
            default -> {
                yield false;
            }
        };
        if (!valid) {
            throw new IllegalArgumentException("审批人规则参数类型非法: " + key);
        }
    }

    /**
     * @return 稳定规则编码
     */
    @Override
    public ApprovalRuleCode code() {
        return descriptor.code();
    }

    /**
     * @return 规则描述
     */
    @Override
    public ApprovalRuleDescriptor descriptor() {
        return descriptor;
    }

    /**
     * @param parameters 规则参数
     */
    @Override
    public void validateConfig(Map<String, Object> parameters) {
        Map<String, Object> values = parameters == null ? Map.of() : parameters;
        for (String key : values.keySet()) {
            if (!descriptor.parameterSchema().containsKey(key)) {
                throw new IllegalArgumentException("审批人规则包含未知参数: " + key);
            }
        }
        for (String key : descriptor.parameterSchema().keySet()) {
            boolean sameDepartmentFilter = code() == ApprovalRuleCode.SAME_DEPARTMENT_USERS
                    && Set.of(WorkflowAssigneeConstants.ROLE_IDS, WorkflowAssigneeConstants.POST_IDS).contains(key);
            if (!OPTIONAL_PARAMETERS.contains(key) && !sameDepartmentFilter && !hasValue(values.get(key))) {
                throw new IllegalArgumentException("审批人规则缺少参数: " + key);
            }
            validateParameterType(key, descriptor.parameterSchema().get(key), values.get(key));
        }
        String emptyStrategy = text(values.get(WorkflowAssigneeConstants.EMPTY_STRATEGY));
        if (emptyStrategy != null && !WorkflowAssigneeConstants.EMPTY_FAIL.equals(emptyStrategy)) {
            throw new IllegalArgumentException("首期审批人为空策略只支持 FAIL");
        }
        if (code() == ApprovalRuleCode.SAME_DEPARTMENT_USERS
                && strings(values.get(WorkflowAssigneeConstants.ROLE_IDS)).isEmpty() && strings(values.get(WorkflowAssigneeConstants.POST_IDS)).isEmpty()) {
            throw new IllegalArgumentException("同部门人员规则必须至少配置角色或岗位");
        }
        if (code() == ApprovalRuleCode.STARTER_SELECTED) {
            int min = integer(values.get(WorkflowAssigneeConstants.MIN_COUNT), 1);
            int max = integer(values.get(WorkflowAssigneeConstants.MAX_COUNT), min);
            if (min < 1 || max < min) {
                throw new IllegalArgumentException("发起人选人人数范围非法");
            }
        }
    }

    /**
     * 解析规则配置对应的有效审批人。
     *
     * @param application       工作流申请
     * @param formData          业务数据快照
     * @param starterSelections 发起人选人结果
     * @param parameters        规则参数
     * @return 审批人标识集合
     */
    @Override
    public List<String> resolve(WorkflowApplication application, Map<String, Object> formData,
                                Map<String, List<String>> starterSelections, Map<String, Object> parameters) {
        validateConfig(parameters);
        Map<String, Object> values = parameters == null ? Map.of() : parameters;
        List<String> resolved = switch (code()) {
            case SPECIFIED_USERS -> {
                yield validUsers(strings(values.get(WorkflowAssigneeConstants.USER_IDS)));
            }
            case ROLE_USERS -> {
                yield directory(WorkflowOrganizationQueryType.ROLE_USERS.name(), List.of(), strings(values.get(WorkflowAssigneeConstants.ROLE_IDS)), List.of(),
                        scopedDepartment(application, values), null, null, null);
            }
            case POST_USERS -> {
                yield directory(WorkflowOrganizationQueryType.POST_USERS.name(), List.of(), List.of(), strings(values.get(WorkflowAssigneeConstants.POST_IDS)),
                        scopedDepartment(application, values), null, null, null);
            }
            case SAME_DEPARTMENT_USERS -> {
                yield directory(WorkflowOrganizationQueryType.DEPARTMENT_USERS.name(), List.of(), strings(values.get(WorkflowAssigneeConstants.ROLE_IDS)),
                        strings(values.get(WorkflowAssigneeConstants.POST_IDS)), sourceDepartment(application, formData, values), null, null, null);
            }
            case DEPARTMENT_LEADER -> {
                yield directory(WorkflowOrganizationQueryType.DEPARTMENT_LEADERS.name(), List.of(), List.of(), List.of(),
                        sourceDepartment(application, formData, values), null, integer(values.get(WorkflowAssigneeConstants.LEADER_LEVEL), 1), true);
            }
            case DIRECT_MANAGER -> {
                yield directory(WorkflowOrganizationQueryType.MANAGERS.name(), List.of(), List.of(), List.of(), null,
                        sourceUser(application, formData, values), 1, true);
            }
            case MULTI_LEVEL_MANAGER -> {
                yield directory(WorkflowOrganizationQueryType.MANAGERS.name(), List.of(), List.of(), List.of(), null,
                        application.getApplicantId(), integer(values.get(WorkflowAssigneeConstants.LEVELS), 1),
                        booleanValue(values.get(WorkflowAssigneeConstants.INCLUDE_DIRECT_MANAGER), true));
            }
            case STARTER_SELECTED -> {
                String key = text(values.get(WorkflowAssigneeConstants.SELECTION_KEY));
                List<String> selected = starterSelections.getOrDefault(key, List.of());
                int min = integer(values.get(WorkflowAssigneeConstants.MIN_COUNT), 1);
                int max = integer(values.get(WorkflowAssigneeConstants.MAX_COUNT), min);
                if (selected.size() < min || selected.size() > max) {
                    throw new ServiceException("发起人选人人数不符合流程配置: " + key);
                }
                yield validUsers(selected);
            }
            case FORM_FIELD_USERS -> {
                yield validUsers(strings(formData.get(text(values.get(WorkflowAssigneeConstants.FIELD_KEY)))));
            }
        };
        List<String> result = new ArrayList<>(new LinkedHashSet<>(resolved));
        if (result.isEmpty()) {
            throw new ServiceException("审批人规则未解析到有效人员: " + code());
        }
        return List.copyOf(result);
    }

    /**
     * 通过组织目录筛选有效的用户标识。
     *
     * @param userIds 待校验用户集合
     * @return 有效审批人集合
     */
    private List<String> validUsers(List<String> userIds) {
        return directory(WorkflowOrganizationQueryType.USERS.name(), userIds, List.of(), List.of(), null, null, null, null);
    }

    /**
     * 按受控查询类型解析组织目录用户。
     *
     * @param type          组织查询类型
     * @param users         用户集合
     * @param roles         角色集合
     * @param posts         岗位集合
     * @param departmentId  部门标识
     * @param userId        上级查询的起点用户
     * @param levels        查询层级
     * @param includeDirect 是否包含直属上级
     * @return 审批人标识集合
     */
    private List<String> directory(String type, List<String> users, List<String> roles, List<String> posts,
                                   String departmentId, String userId, Integer levels, Boolean includeDirect) {
        OrganizationDirectoryPort.OrganizationQuery query = new OrganizationDirectoryPort.OrganizationQuery(
                type, users, roles, posts, departmentId, userId, levels, includeDirect);
        return organizationDirectory.resolve(query).stream()
                .map(OrganizationDirectoryPort.OrganizationUser::userId).toList();
    }
}
