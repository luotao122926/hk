package com.hk.workflow.core.command;

import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 业务侧工作流提交命令。
 *
 * @author hk
 * @date 2026-10-13 09:55:00
 */
public final class WorkflowSubmitCommand<T> {

    /**
     * 业务类型。
     */
    private final String businessType;

    /**
     * 全局业务标识。
     */
    private final String businessId;

    /**
     * 业务表单展示值快照。
     */
    private final Map<String, Object> displayData;

    /**
     * 可选申请标题。
     */
    private final String title;

    /**
     * 按稳定选择键保存的发起人选人结果。
     */
    private final Map<String, List<String>> starterSelections;

    /**
     * 带字段声明的业务数据。
     */
    private final T data;

    /**
     * 使用构建器创建不可变提交命令。
     *
     * @param builder 已配置的命令构建器
     */
    private WorkflowSubmitCommand(Builder<T> builder) {
        this.businessType = builder.businessType;
        this.businessId = builder.businessId;
        this.displayData = builder.displayData == null ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(builder.displayData));
        this.data = builder.data;
        this.title = builder.title;
        this.starterSelections = immutableSelections(builder.starterSelections);
    }

    /**
     * 创建命令构建器。
     *
     * @return 命令构建器
     */
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    /**
     * 获取业务类型。
     *
     * @return 业务类型
     */
    public String businessType() {
        return businessType;
    }

    /**
     * 获取全局业务标识。
     *
     * @return 全局业务标识
     */
    public String businessId() {
        return businessId;
    }

    /**
     * 获取业务表单展示值快照。
     *
     * @return 展示值快照
     */
    public Map<String, Object> displayData() {
        return displayData;
    }

    /**
     * 获取申请标题。
     *
     * @return 申请标题
     */
    public String title() {
        return title;
    }

    /**
     * 获取待采集的业务数据。
     *
     * @return 业务数据
     */
    public T data() {
        return data;
    }

    /**
     * 获取发起人选人结果。
     *
     * @return 发起人选人结果
     */
    public Map<String, List<String>> starterSelections() {
        return starterSelections;
    }

    /**
     * 发布发起人选人结果。
     *
     * @param source 原始选人结果
     * @return 不可变选人结果
     */
    private static Map<String, List<String>> immutableSelections(Map<String, List<String>> source) {
        if (CollectionUtils.isEmpty(source)) {
            return Map.of();
        }
        LinkedHashMap<String, List<String>> result = new LinkedHashMap<>();
        source.forEach((key, value) -> result.put(key, value == null ? List.of() : List.copyOf(value)));
        return Map.copyOf(result);
    }

    /**
     * 工作流提交命令构建器。
     *
     * @author hk
     * @date 2026-10-13 09:55:00
     */
    public static final class Builder<T> {

        /**
         * 业务类型。
         */
        private String businessType;

        /**
         * 全局业务标识。
         */
        private String businessId;

        /**
         * 业务表单展示值快照。
         */
        private Map<String, Object> displayData;

        /**
         * 可选申请标题。
         */
        private String title;

        /**
         * 发起人选人结果。
         */
        private Map<String, List<String>> starterSelections;

        /**
         * 待采集的业务数据。
         */
        private T data;

        /**
         * 创建业务数据提交命令构建器。
         */
        private Builder() {
        }

        /**
         * 设置待采集的业务数据。
         *
         * @param value 业务数据
         * @return 当前构建器
         */
        public Builder<T> data(T value) {
            this.data = value;
            return this;
        }

        /**
         * 设置业务类型。
         *
         * @param value 业务类型
         * @return 当前构建器
         */
        public Builder<T> businessType(String value) {
            this.businessType = value;
            return this;
        }

        /**
         * 设置全局业务标识。
         *
         * @param value 全局业务标识
         * @return 当前构建器
         */
        public Builder<T> businessId(String value) {
            this.businessId = value;
            return this;
        }

        /**
         * 设置表单展示值快照。
         *
         * @param value 展示值快照
         * @return 当前构建器
         */
        public Builder<T> displayData(Map<String, Object> value) {
            this.displayData = value;
            return this;
        }

        /**
         * 设置申请标题。
         *
         * @param value 申请标题
         * @return 当前构建器
         */
        public Builder<T> title(String value) {
            this.title = value;
            return this;
        }

        /**
         * 设置发起人选人结果。
         *
         * @param value 发起人选人结果
         * @return 当前构建器
         */
        public Builder<T> starterSelections(Map<String, List<String>> value) {
            this.starterSelections = value;
            return this;
        }

        /**
         * 构造提交命令。
         *
         * @return 构造完成的命令
         */
        public WorkflowSubmitCommand<T> build() {
            return new WorkflowSubmitCommand<>(this);
        }
    }
}
