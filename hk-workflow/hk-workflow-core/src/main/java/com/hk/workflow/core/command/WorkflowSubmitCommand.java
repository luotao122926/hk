package com.hk.workflow.core.command;

import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 业务侧工作流提交命令。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public final class WorkflowSubmitCommand {

    /**
     * 业务类型。
     */
    private final String businessType;

    /**
     * 已发布流程版本标识。
     */
    private final Long processVersionId;

    /**
     * 全局业务标识。
     */
    private final String businessId;

    /**
     * 业务表单数据。
     */
    private final Map<String, Object> formData;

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

    private WorkflowSubmitCommand(Builder builder) {
        this.businessType = builder.businessType;
        this.processVersionId = builder.processVersionId;
        this.businessId = builder.businessId;
        this.formData = builder.formData == null ? Map.of() : Map.copyOf(builder.formData);
        this.displayData = builder.displayData == null ? Map.of() : Map.copyOf(builder.displayData);
        this.title = builder.title;
        this.starterSelections = immutableSelections(builder.starterSelections);
    }

    /**
     * 创建命令构建器。
     *
     * @return 命令构建器
     */
    public static Builder builder() {
        return new Builder();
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
     * 获取已发布流程版本标识。
     *
     * @return 流程版本标识
     */
    public Long processVersionId() {
        return processVersionId;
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
     * 获取业务表单数据。
     *
     * @return 业务表单数据
     */
    public Map<String, Object> formData() {
        return formData;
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
     * 获取发起人选人结果。
     *
     * @return 发起人选人结果
     */
    public Map<String, List<String>> starterSelections() {
        return starterSelections;
    }

    /**
     * 冻结发起人选人结果。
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
     * @date 2026-10-08 11:01:10
     */
    public static final class Builder {

        /**
         * 业务类型。
         */
        private String businessType;

        /**
         * 已发布流程版本标识。
         */
        private Long processVersionId;

        /**
         * 全局业务标识。
         */
        private String businessId;

        /**
         * 业务表单数据。
         */
        private Map<String, Object> formData;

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

        private Builder() {
        }

        /**
         * 设置业务类型。
         *
         * @param value 业务类型
         * @return 当前构建器
         */
        public Builder businessType(String value) {
            this.businessType = value;
            return this;
        }

        /**
         * 设置已发布流程版本标识。
         *
         * @param value 流程版本标识
         * @return 当前构建器
         */
        public Builder processVersionId(Long value) {
            this.processVersionId = value;
            return this;
        }

        /**
         * 设置全局业务标识。
         *
         * @param value 全局业务标识
         * @return 当前构建器
         */
        public Builder businessId(String value) {
            this.businessId = value;
            return this;
        }

        /**
         * 设置表单数据。
         *
         * @param value 表单数据
         * @return 当前构建器
         */
        public Builder formData(Map<String, Object> value) {
            this.formData = value;
            return this;
        }

        /**
         * 设置表单展示值快照。
         *
         * @param value 展示值快照
         * @return 当前构建器
         */
        public Builder displayData(Map<String, Object> value) {
            this.displayData = value;
            return this;
        }

        /**
         * 设置申请标题。
         *
         * @param value 申请标题
         * @return 当前构建器
         */
        public Builder title(String value) {
            this.title = value;
            return this;
        }

        /**
         * 设置发起人选人结果。
         *
         * @param value 发起人选人结果
         * @return 当前构建器
         */
        public Builder starterSelections(Map<String, List<String>> value) {
            this.starterSelections = value;
            return this;
        }

        /**
         * 构造提交命令。
         *
         * @return 构造完成的命令
         */
        public WorkflowSubmitCommand build() {
            return new WorkflowSubmitCommand(this);
        }
    }
}
