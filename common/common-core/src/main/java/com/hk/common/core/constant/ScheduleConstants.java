package com.hk.common.core.constant;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 任务调度通用常量
 *
 * @author hk
 */
public class ScheduleConstants {
    public static final String TASK_CLASS_NAME = "TASK_CLASS_NAME";

    /**
     * 执行目标key
     */
    public static final String TASK_PROPERTIES = "TASK_PROPERTIES";

    /**
     * 默认
     */
    public static final String MISFIRE_DEFAULT = "0";

    /**
     * 立即触发执行
     */
    public static final String MISFIRE_IGNORE_MISFIRES = "1";

    /**
     * 触发一次执行
     */
    public static final String MISFIRE_FIRE_AND_PROCEED = "2";

    /**
     * 不触发立即执行
     */
    public static final String MISFIRE_DO_NOTHING = "3";

    public enum Status implements BaseCodeEnum {
        /**
         * 正常
         */
        NORMAL("0", "正常", "String"),

        /**
         * 暂停
         */
        PAUSE("1", "暂停", "String");

        private final String code;

        private final String value;

        private final String valueType;

        Status(String code, String value, String valueType) {
            this.code = code;
            this.value = value;
            this.valueType = valueType;
        }

        @Override
        public String getCode() {
            return code;
        }

        /**
         * 兼容原有调度状态判断，返回状态编码。
         */
        @Override
        public String getValue() {
            return code;
        }

        @Override
        public String getValueType() {
            return valueType;
        }

        public String getLabel() {
            return value;
        }
    }
}
