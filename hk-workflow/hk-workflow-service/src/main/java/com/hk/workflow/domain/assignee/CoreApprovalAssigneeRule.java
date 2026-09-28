package com.hk.workflow.domain.assignee;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.core.enums.WorkflowNodeType;
import com.hk.workflow.core.model.ApprovalRuleDescriptor;

import java.lang.reflect.Array;
import java.util.*;

/**
 * 参数化的内置审批人规则实现。
 *
 * @author hk
 * @date 2026-09-21 18:30:00
 */
public final class CoreApprovalAssigneeRule implements ApprovalAssigneeRule {

    private static final Set<String> OPTIONAL_PARAMETERS = Set.of(
            "departmentScope", "emptyStrategy", "includeDirectManager",
            "minCount", "maxCount", "leaderLevel");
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
                    && Set.of("roleIds", "postIds").contains(key);
            if (!OPTIONAL_PARAMETERS.contains(key) && !sameDepartmentFilter && !hasValue(values.get(key))) {
                throw new IllegalArgumentException("审批人规则缺少参数: " + key);
            }
            validateParameterType(key, descriptor.parameterSchema().get(key), values.get(key));
        }
        String emptyStrategy = text(values.get("emptyStrategy"));
        if (emptyStrategy != null && !"FAIL".equals(emptyStrategy)) {
            throw new IllegalArgumentException("首期审批人为空策略只支持 FAIL");
        }
        if (code() == ApprovalRuleCode.SAME_DEPARTMENT_USERS
                && strings(values.get("roleIds")).isEmpty() && strings(values.get("postIds")).isEmpty()) {
            throw new IllegalArgumentException("同部门人员规则必须至少配置角色或岗位");
        }
        if (code() == ApprovalRuleCode.STARTER_SELECTED) {
            int min = integer(values.get("minCount"), 1);
            int max = integer(values.get("maxCount"), min);
            if (min < 1 || max < min) {
                throw new IllegalArgumentException("发起人选人人数范围非法");
            }
        }
    }

    /**
     * @param context 运行上下文 @param parameters 规则参数 @return 审批人标识
     */
    @Override
    public List<String> resolve(ApprovalRuleContext context, Map<String, Object> parameters) {
        validateConfig(parameters);
        Map<String, Object> values = parameters == null ? Map.of() : parameters;
        List<String> resolved = switch (code()) {
            case SPECIFIED_USERS -> validUsers(strings(values.get("userIds")));
            case ROLE_USERS -> directory("ROLE_USERS", List.of(), strings(values.get("roleIds")), List.of(),
                    scopedDepartment(context, values), null, null, null);
            case POST_USERS -> directory("POST_USERS", List.of(), List.of(), strings(values.get("postIds")),
                    scopedDepartment(context, values), null, null, null);
            case SAME_DEPARTMENT_USERS -> directory("DEPARTMENT_USERS", List.of(), strings(values.get("roleIds")),
                    strings(values.get("postIds")), sourceDepartment(context, values), null, null, null);
            case DEPARTMENT_LEADER -> directory("DEPARTMENT_LEADERS", List.of(), List.of(), List.of(),
                    sourceDepartment(context, values), null, integer(values.get("leaderLevel"), 1), true);
            case DIRECT_MANAGER -> directory("MANAGERS", List.of(), List.of(), List.of(), null,
                    sourceUser(context, values), 1, true);
            case MULTI_LEVEL_MANAGER -> directory("MANAGERS", List.of(), List.of(), List.of(), null,
                    context.applicantId(), integer(values.get("levels"), 1),
                    booleanValue(values.get("includeDirectManager"), true));
            case STARTER_SELECTED -> starterSelected(context, values);
            case FORM_FIELD_USERS -> validUsers(strings(context.formData().get(text(values.get("fieldKey")))));
        };
        List<String> result = new ArrayList<>(new LinkedHashSet<>(resolved));
        if (result.isEmpty()) {
            throw new ServiceException("审批人规则未解析到有效人员: " + code());
        }
        return List.copyOf(result);
    }

    private List<String> starterSelected(ApprovalRuleContext context, Map<String, Object> values) {
        String key = text(values.get("selectionKey"));
        List<String> selected = context.starterSelections().getOrDefault(key, List.of());
        int min = integer(values.get("minCount"), 1);
        int max = integer(values.get("maxCount"), min);
        if (selected.size() < min || selected.size() > max) {
            throw new ServiceException("发起人选人人数不符合流程配置: " + key);
        }
        return validUsers(selected);
    }

    private List<String> validUsers(List<String> userIds) {
        return directory("USERS", userIds, List.of(), List.of(), null, null, null, null);
    }

    private List<String> directory(String type, List<String> users, List<String> roles, List<String> posts,
                                   String departmentId, String userId, Integer levels, Boolean includeDirect) {
        OrganizationDirectoryPort.OrganizationQuery query = new OrganizationDirectoryPort.OrganizationQuery(
                type, users, roles, posts, departmentId, userId, levels, includeDirect);
        return organizationDirectory.resolve(query).stream()
                .map(OrganizationDirectoryPort.OrganizationUser::userId).toList();
    }

    private static String scopedDepartment(ApprovalRuleContext context, Map<String, Object> values) {
        return "APPLICANT_DEPARTMENT".equals(text(values.get("departmentScope")))
                ? context.applicantDeptId() : null;
    }

    private static String sourceDepartment(ApprovalRuleContext context, Map<String, Object> values) {
        String source = text(values.get("source"));
        if (source == null || "APPLICANT_DEPARTMENT".equals(source) || "APPLICANT".equals(source)) {
            return context.applicantDeptId();
        }
        String fieldKey = text(values.get("departmentFieldKey"));
        Object value = fieldKey == null ? context.formData().get(source) : context.formData().get(fieldKey);
        return text(value);
    }

    private static String sourceUser(ApprovalRuleContext context, Map<String, Object> values) {
        String source = text(values.get("source"));
        if (source == null || "APPLICANT".equals(source)) {
            return context.applicantId();
        }
        String fieldKey = text(values.get("userFieldKey"));
        Object value = fieldKey == null ? context.formData().get(source) : context.formData().get(fieldKey);
        return text(value);
    }

    private static List<String> strings(Object value) {
        if (value == null) {
            return List.of();
        }
        if (value instanceof Collection<?> collection) {
            return collection.stream().filter(java.util.Objects::nonNull).map(String::valueOf)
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

    private static String text(Object value) {
        return value == null || String.valueOf(value).isBlank() ? null : String.valueOf(value);
    }

    private static int integer(Object value, int defaultValue) {
        return value == null ? defaultValue : Integer.parseInt(String.valueOf(value));
    }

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
            case "string" -> value instanceof CharSequence;
            case "string[]" -> value instanceof Collection<?> || value.getClass().isArray();
            case "integer" -> value instanceof Number || String.valueOf(value).matches("-?\\d+");
            case "boolean" -> value instanceof Boolean
                    || Set.of("true", "false").contains(String.valueOf(value).toLowerCase());
            default -> false;
        };
        if (!valid) {
            throw new IllegalArgumentException("审批人规则参数类型非法: " + key);
        }
    }
}
