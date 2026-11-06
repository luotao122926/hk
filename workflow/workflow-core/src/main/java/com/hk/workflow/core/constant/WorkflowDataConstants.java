package com.hk.workflow.core.constant;

import com.hk.common.core.utils.DateUtils;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * 工作流业务字段的契约限制与展示格式，供 SDK 和工作流服务共同使用。
 *
 * @author hk
 * @date 2026-10-13 16:28:43
 */
public final class WorkflowDataConstants {

    /**
     * 从根字段层计算的最大嵌套深度，根层深度为零。
     */
    public static final int MAX_FIELD_DEPTH = 8;

    /**
     * 每层允许定义的最大字段数量。
     */
    public static final int MAX_FIELDS_PER_LEVEL = 200;

    /**
     * 字段展示名称的最大字符数。
     */
    public static final int MAX_FIELD_LABEL_LENGTH = 100;

    /**
     * 一个子数据集允许提交的最大明细行数。
     */
    public static final int MAX_DATASET_ROWS = 1000;

    /**
     * 字段编码规则，字母开头，仅允许字母、数字和下划线，最多六十四个字符。
     */
    public static final Pattern FIELD_KEY_PATTERN = Pattern.compile("[A-Za-z][A-Za-z0-9_]{0,63}");

    /**
     * 日期时间精确到分钟的展示格式。
     */
    public static final String DATE_TIME_MINUTE_FORMAT = "yyyy-MM-dd HH:mm";

    /**
     * 仅展示小时和分钟的格式。
     */
    public static final String TIME_MINUTE_FORMAT = "HH:mm";

    /**
     * 日期字段允许使用的展示格式。
     */
    public static final Set<String> DATE_DISPLAY_FORMATS = Set.of(DateUtils.YYYY_MM_DD, DateUtils.YYYY_MM);

    /**
     * 日期时间字段允许使用的展示格式。
     */
    public static final Set<String> DATE_TIME_DISPLAY_FORMATS = Set.of(
            DateUtils.YYYY_MM_DD_HH_MM_SS, DateUtils.YYYY_MM_DD, DateUtils.YYYY_MM,
            TIME_MINUTE_FORMAT, DATE_TIME_MINUTE_FORMAT);

    /**
     * 中文日期时间文本中的日期与时间分隔符。
     */
    public static final char DATE_TIME_SEPARATOR = ' ';

    /**
     * ISO 日期时间文本中的日期与时间分隔符。
     */
    public static final char ISO_DATE_TIME_SEPARATOR = 'T';

    /**
     * 布尔真值的展示名称。
     */
    public static final String BOOLEAN_TRUE_LABEL = "是";

    /**
     * 布尔假值的展示名称。
     */
    public static final String BOOLEAN_FALSE_LABEL = "否";

    /**
     * 金额展示使用的人民币符号。
     */
    public static final String MONEY_SYMBOL = "￥";

    /**
     * 金额展示使用的千位分隔及两位小数格式。
     */
    public static final String MONEY_FORMAT = "#,##0.00";

    /**
     * 禁止实例化常量类。
     */
    private WorkflowDataConstants() {
    }
}
