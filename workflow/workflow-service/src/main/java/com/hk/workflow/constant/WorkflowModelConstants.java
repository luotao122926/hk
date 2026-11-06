package com.hk.workflow.constant;

import com.hk.common.core.enums.DataType;

/**
 * 工作流画布模型的字段协议、编排值和编码校验规则。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
public final class WorkflowModelConstants {

    /**
     * 节点集合。
     */
    public static final String NODES = "nodes";

    /**
     * 连线集合。
     */
    public static final String EDGES = "edges";

    /**
     * 业务字段集合。
     */
    public static final String FIELDS = "fields";

    /**
     * 节点编码。
     */
    public static final String NODE_ID = "nodeId";

    /**
     * 标识。
     */
    public static final String ID = "id";

    /**
     * 节点类型。
     */
    public static final String NODE_TYPE = "nodeType";

    /**
     * 兼容类型。
     */
    public static final String TYPE = "type";

    /**
     * 显示名称。
     */
    public static final String LABEL = "label";

    /**
     * 画布节点坐标。
     */
    public static final String POSITION = "position";

    /**
     * 画布横向坐标。
     */
    public static final String POSITION_X = "x";

    /**
     * 画布纵向坐标。
     */
    public static final String POSITION_Y = "y";

    /**
     * 兼容名称。
     */
    public static final String NAME = "name";

    /**
     * 字段编码。
     */
    public static final String KEY = "key";

    /**
     * 子字段集合。
     */
    public static final String CHILDREN = "children";

    /**
     * 来源。
     */
    public static final String SOURCE = "source";

    /**
     * 连线目标。
     */
    public static final String TARGET = "target";

    /**
     * 分支条件。
     */
    public static final String CONDITION = "condition";

    /**
     * 客户端条件表达式。
     */
    public static final String CONDITION_EXPRESSION = "conditionExpression";

    /**
     * 默认分支。
     */
    public static final String DEFAULT_FLOW = "defaultFlow";

    /**
     * 条件字段。
     */
    public static final String FIELD = "field";

    /**
     * 比较操作符。
     */
    public static final String OPERATOR = "operator";

    /**
     * 比较值。
     */
    public static final String VALUE = "value";

    /**
     * 数据类型。
     */
    public static final String DATA_TYPE = "dataType";

    /**
     * 数据来源类型。
     */
    public static final String SOURCE_TYPE = "sourceType";

    /**
     * 显示组件。
     */
    public static final String COMPONENT = "component";

    /**
     * 是否多选。
     */
    public static final String MULTIPLE = "multiple";

    /**
     * 是否允许条件判断。
     */
    public static final String CONDITION_ENABLED = "conditionEnabled";

    /**
     * 业务类型。
     */
    public static final String BUSINESS_TYPE = "businessType";

    /**
     * 详情页面编码。
     */
    public static final String DETAIL_PAGE_CODE = "detailPageCode";

    /**
     * 审批人规则编码。
     */
    public static final String ASSIGNEE_RULE_CODE = "assigneeRuleCode";

    /**
     * 审批人规则参数。
     */
    public static final String ASSIGNEE_RULE_PARAMS = "assigneeRuleParams";

    /**
     * 审批人规则展示名称。
     */
    public static final String ASSIGNEE_DISPLAY = "assigneeDisplay";

    /**
     * 兼容规则参数。
     */
    public static final String RULE_PARAMS = "ruleParams";

    /**
     * 允许的审批动作。
     */
    public static final String ALLOWED_ACTIONS = "allowedActions";

    /**
     * 字段展示权限。
     */
    public static final String FIELD_PERMISSIONS = "fieldPermissions";

    /**
     * 业务字段绑定。
     */
    public static final String FORM_FIELD_BINDINGS = "formFieldBindings";

    /**
     * 通知策略。
     */
    public static final String NOTIFICATION_POLICY = "notificationPolicy";

    /**
     * 进入节点通知开关。
     */
    public static final String ON_ENTER = "onEnter";

    /**
     * 通知通道。
     */
    public static final String CHANNELS = "channels";

    /**
     * 分支编排角色。
     */
    public static final String GATEWAY_ROLE = "gatewayRole";

    /**
     * 分支对应的汇合节点编码。
     */
    public static final String JOIN_NODE_ID = "joinNodeId";

    /**
     * 会签执行模式。
     */
    public static final String MULTI_INSTANCE_MODE = "multiInstanceMode";

    /**
     * 会签通过模式。
     */
    public static final String APPROVAL_MODE = "approvalMode";

    /**
     * 分支拆分角色。
     */
    public static final String GATEWAY_SPLIT = "SPLIT";

    /**
     * 分支汇合角色。
     */
    public static final String GATEWAY_JOIN = "JOIN";

    /**
     * 分支路由角色。
     */
    public static final String GATEWAY_ROUTE = "ROUTE";

    /**
     * 串行会签模式。
     */
    public static final String MULTI_INSTANCE_SEQUENTIAL = "SEQUENTIAL";

    /**
     * 任意一人通过模式。
     */
    public static final String APPROVAL_ANY = "ANY";

    /**
     * 说明组件。
     */
    public static final String DESCRIPTION_COMPONENT = "description";

    /**
     * 日期区间组件。
     */
    public static final String DATE_RANGE_COMPONENT = "date-range";

    /**
     * 时间区间组件。
     */
    public static final String DATETIME_RANGE_COMPONENT = "datetime-range";

    /**
     * 兼容的接口字段类型。
     */
    public static final String LEGACY_API_DATA_TYPE = DataType.API.name();

    /**
     * 兼容的数组字段类型。
     */
    public static final String LEGACY_ARRAY_DATA_TYPE = DataType.ARRAY.name();

    /**
     * 节点编码校验表达式。
     */
    public static final String NODE_CODE_PATTERN = "[A-Za-z][A-Za-z0-9_-]{0,127}";

    /**
     * 条件字段路径校验表达式。
     */
    public static final String CONDITION_FIELD_PATTERN = "[A-Za-z][A-Za-z0-9_.]{0,127}";

    /**
     * 禁止实例化常量类。
     */
    private WorkflowModelConstants() {
    }
}
