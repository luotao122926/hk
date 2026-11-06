package com.hk.workflow.domain.process;

import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.constant.WorkflowModelConstants;
import com.hk.workflow.core.enums.WorkflowDataType;
import com.hk.workflow.core.enums.WorkflowSourceType;
import com.hk.workflow.domain.enums.WorkflowBranchOperator;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 流程分支结构化条件的校验与计算，不执行客户端表达式。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
public final class WorkflowBranchConditionSupport {

    /**
     * 分支可使用的比较操作符。
     */
    private static final Set<String> OPERATORS = Set.of(WorkflowBranchOperator.EQ.name(), WorkflowBranchOperator.NE.name(), WorkflowBranchOperator.GT.name(), WorkflowBranchOperator.GTE.name(), WorkflowBranchOperator.LT.name(), WorkflowBranchOperator.LTE.name(), WorkflowBranchOperator.CONTAINS.name(), WorkflowBranchOperator.NOT_CONTAINS.name());

    /**
     * 禁止实例化条件工具。
     */
    private WorkflowBranchConditionSupport() {
    }

    /**
     * 校验分支条件的基础结构及比较值。
     *
     * @param condition 结构化条件
     * @throws ServiceException 条件不符合受控协议时抛出
     */
    public static void validate(JSONObject condition) {
        if (condition == null) {
            return;
        }
        String field = condition.getString(WorkflowModelConstants.FIELD);
        if (field == null || !field.matches(WorkflowModelConstants.CONDITION_FIELD_PATTERN)) {
            throw new ServiceException("分支条件必须选择有效的表单字段");
        }
        if (!OPERATORS.contains(condition.getString(WorkflowModelConstants.OPERATOR))) {
            throw new ServiceException("分支条件比较方式不受支持");
        }
        Object value = condition.get(WorkflowModelConstants.VALUE);
        if (!(value instanceof String || value instanceof Number || value instanceof Boolean)) {
            throw new ServiceException("分支条件必须填写单个有效的比较值");
        }
        if (!Set.of(WorkflowModelConstants.FIELD, WorkflowModelConstants.OPERATOR, WorkflowModelConstants.VALUE).containsAll(condition.keySet())) {
            throw new ServiceException("分支条件包含不支持的属性");
        }
    }

    /**
     * 根据绑定表单字段类型检查条件操作符与比较值。
     *
     * @param condition 结构化条件
     * @param field     绑定版本中的表单字段元数据
     * @throws ServiceException 字段不存在或条件类型不兼容时抛出
     */
    public static void validateField(JSONObject condition, JSONObject field) {
        validate(condition);
        if (condition == null) {
            return;
        }
        if (field == null) {
            throw new ServiceException("分支条件引用了不存在的表单字段: " + condition.getString(WorkflowModelConstants.FIELD));
        }
        if (!Boolean.TRUE.equals(field.getBoolean(WorkflowModelConstants.CONDITION_ENABLED))) {
            throw new ServiceException("该字段未开放分支条件：" + condition.getString(WorkflowModelConstants.FIELD));
        }
        String type = field.getString(WorkflowModelConstants.DATA_TYPE);
        String component = field.getString(WorkflowModelConstants.COMPONENT);
        String operator = condition.getString(WorkflowModelConstants.OPERATOR);
        boolean ordered = Set.of(WorkflowDataType.NUMBER.name(), WorkflowDataType.DATE.name(), WorkflowDataType.DATETIME.name()).contains(type);
        boolean contains = WorkflowDataType.STRING.name().equals(type) || Boolean.TRUE.equals(field.getBoolean(WorkflowModelConstants.MULTIPLE));
        if (Set.of(WorkflowBranchOperator.GT.name(), WorkflowBranchOperator.GTE.name(), WorkflowBranchOperator.LT.name(), WorkflowBranchOperator.LTE.name()).contains(operator) && !ordered
                || Set.of(WorkflowBranchOperator.CONTAINS.name(), WorkflowBranchOperator.NOT_CONTAINS.name()).contains(operator) && !contains
                || Set.of(WorkflowModelConstants.DESCRIPTION_COMPONENT, WorkflowModelConstants.DATE_RANGE_COMPONENT, WorkflowModelConstants.DATETIME_RANGE_COMPONENT).contains(component == null ? "" : component)) {
            throw new ServiceException("分支条件比较方式与字段类型不匹配: " + condition.getString(WorkflowModelConstants.FIELD));
        }
        Object value = condition.get(WorkflowModelConstants.VALUE);
        if (WorkflowDataType.NUMBER.name().equals(type) && !(value instanceof Number)
                || WorkflowDataType.BOOLEAN.name().equals(type) && !(value instanceof Boolean)
                || Set.of(WorkflowDataType.STRING.name(), WorkflowDataType.DATE.name(), WorkflowDataType.DATETIME.name()).contains(type) && !(value instanceof String)) {
            throw new ServiceException("分支条件比较值与字段类型不匹配: " + condition.getString(WorkflowModelConstants.FIELD));
        }
    }

    /**
     * 对申请发布表单数据计算结构化条件。
     *
     * @param condition 结构化条件，空条件表示无条件分支
     * @param data      发布表单数据
     * @return 条件是否成立
     */
    public static boolean matches(JSONObject condition, Map<String, Object> data) {
        return matches(condition, data, null);
    }

    /**
     * 按绑定字段组件区分文本包含与人员成员判断。
     *
     * @param condition     分支条件
     * @param data          发布表单数据
     * @param fieldMetadata 发布字段元数据
     * @return 条件是否成立
     */
    public static boolean matches(JSONObject condition, Map<String, Object> data, JSONObject fieldMetadata) {
        if (condition == null) {
            return true;
        }
        validate(condition);
        String field = condition.getString(WorkflowModelConstants.FIELD);
        Object left = data.get(field);
        if (!data.containsKey(field)) {
            Object current = data;
            for (String part : field.split("\\.")) {
                current = current instanceof Map<?, ?> values ? values.get(part) : null;
            }
            left = current;
        }
        Object right = condition.get(WorkflowModelConstants.VALUE);
        if (left == null) {
            return false;
        }
        boolean personnel = fieldMetadata != null && WorkflowSourceType.BUSINESS.name().equals(fieldMetadata.getString(WorkflowModelConstants.SOURCE_TYPE));
        return switch (WorkflowBranchOperator.valueOf(condition.getString(WorkflowModelConstants.OPERATOR))) {
            case EQ -> {
                yield equal(left, right);
            }
            case NE -> {
                yield !equal(left, right);
            }
            case GT -> {
                yield compare(left, right) > 0;
            }
            case GTE -> {
                yield compare(left, right) >= 0;
            }
            case LT -> {
                yield compare(left, right) < 0;
            }
            case LTE -> {
                yield compare(left, right) <= 0;
            }
            case CONTAINS -> {
                yield personnel ? containsPerson(left, right) : contains(left, right);
            }
            case NOT_CONTAINS -> {
                yield personnel ? !containsPerson(left, right) : !contains(left, right);
            }
            default -> {
                yield false;
            }
        };
    }

    /**
     * 比较数值或日期时间字符串。
     *
     * @param left  字段值
     * @param right 比较值
     * @return 比较结果
     */
    private static int compare(Object left, Object right) {
        if (left instanceof Number && right instanceof Number) {
            return new BigDecimal(left.toString()).compareTo(new BigDecimal(right.toString()));
        }
        return String.valueOf(left).replace('T', ' ').compareTo(String.valueOf(right).replace('T', ' '));
    }

    /**
     * 检查人员集合成员或字符串子串。
     *
     * @param left  字段值
     * @param right 比较值
     * @return 是否包含
     */
    private static boolean contains(Object left, Object right) {
        return left instanceof Collection<?> values ? values.stream().anyMatch(value -> equal(value, right))
                : String.valueOf(left).contains(String.valueOf(right));
    }

    /**
     * 精确判断人员标识，避免把标识的一部分当作文本子串命中。
     *
     * @param left  人员或人员集合
     * @param right 比较人员标识
     * @return 是否包含指定人员
     */
    private static boolean containsPerson(Object left, Object right) {
        return left instanceof Collection<?> values ? values.stream().anyMatch(value -> equal(value, right)) : equal(left, right);
    }

    /**
     * 比较标量值或集合成员，人员标识兼容字符串与数字形式。
     *
     * @param left  字段值
     * @param right 比较值
     * @return 是否相等
     */
    private static boolean equal(Object left, Object right) {
        if (left instanceof Collection<?> values) {
            return values.size() == 1 && equal(values.iterator().next(), right);
        }
        if (left instanceof Number && right instanceof Number) {
            return compare(left, right) == 0;
        }
        return Objects.equals(String.valueOf(left), String.valueOf(right));
    }
}
