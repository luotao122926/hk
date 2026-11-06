package com.hk.common.calculation.service;

import com.hk.common.calculation.cache.CalculationRuleRedisCache;
import com.hk.common.calculation.model.CalculationInputDefinition;
import com.hk.common.calculation.model.CalculationResult;
import com.hk.common.calculation.model.CalculationRuleDefinition;
import com.hk.common.calculation.support.CalculationExpressionFunctions;
import com.hk.common.calculation.support.CalculationMapAccessor;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.DataType;
import com.hk.common.core.exception.ServiceException;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

/**
 * 基于 Redis 规则定义执行计算的公共引擎。
 *
 * @author hk
 * @date 2026-08-19 17:00:00
 */
public class CalculationRuleEngine {

    /**
     * 允许的变量名称格式。
     */
    private static final Pattern VARIABLE_NAME_PATTERN = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    /**
     * 支持省略井号前缀的白名单函数。
     */
    private static final Pattern FUNCTION_PATTERN = Pattern.compile("(?<![#A-Za-z0-9_])(round|min|max|abs)\\s*\\(");

    /**
     * 禁止出现在表达式中的高风险语法。
     */
    private static final Pattern FORBIDDEN_PATTERN = Pattern.compile(
            "(?i)(T\\s*\\(|new\\s+|@[_A-Za-z]|#root|#this|getClass|classLoader|runtime|processBuilder)"
    );

    /**
     * 支持的输入参数类型。
     */
    private static final Set<String> INPUT_TYPES = Set.of(DataType.NUMBER.name(), DataType.STRING.name(), DataType.BOOLEAN.name(),
            DataType.DATE.name(), DataType.DATETIME.name());

    /**
     * 支持的计算结果类型。
     */
    private static final Set<String> RESULT_TYPES = Set.of(DataType.NUMBER.name(), DataType.STRING.name(), DataType.BOOLEAN.name());

    /**
     * 默认数字结果小数位数。
     */
    private static final int DEFAULT_DECIMAL_SCALE = 2;

    /**
     * 最大数字结果小数位数。
     */
    private static final int MAX_DECIMAL_SCALE = 10;

    /**
     * 计算规则 Redis 缓存。
     */
    private final CalculationRuleRedisCache ruleCache;

    /**
     * 创建公共计算规则引擎。
     *
     * @param ruleCache 计算规则 Redis 缓存
     */
    public CalculationRuleEngine(CalculationRuleRedisCache ruleCache) {
        this.ruleCache = ruleCache;
    }

    /**
     * 从 Redis 获取启用规则并执行计算。
     *
     * @param ruleCode 规则编码
     * @param input    输入参数
     * @return 计算结果
     * @throws ServiceException 规则不存在、已停用或执行失败时抛出
     */
    public CalculationResult execute(String ruleCode, Map<String, Object> input) {
        CalculationRuleDefinition definition = ruleCache.get(ruleCode);
        if (definition == null) {
            throw new ServiceException("计算规则不存在或未加载：" + ruleCode);
        }
        if (!CommonStatus.ENABLED.getCode().equals(definition.getStatus())) {
            throw new ServiceException("计算规则已停用：" + ruleCode);
        }
        return execute(definition, input);
    }

    /**
     * 执行指定规则定义，供规则测试使用。
     *
     * @param definition 规则定义
     * @param input      输入参数
     * @return 计算结果
     * @throws ServiceException 规则定义或输入不合法时抛出
     */
    public CalculationResult execute(CalculationRuleDefinition definition, Map<String, Object> input) {
        List<CalculationInputDefinition> definitions = definition.getInputDefinitions();
        validateDefinitions(definitions);
        return evaluate(definition.getRuleCode(), definition.getExpression(), definitions,
                definition.getResultType(), definition.getDecimalScale(), input == null ? Map.of() : input);
    }

    /**
     * 校验规则定义是否能够安全执行。
     *
     * @param definition 规则定义
     * @throws ServiceException 规则定义不合法时抛出
     */
    public void validate(CalculationRuleDefinition definition) {
        List<CalculationInputDefinition> definitions = definition.getInputDefinitions();
        validateDefinitions(definitions);
        Map<String, Object> sampleInput = new HashMap<>();
        for (CalculationInputDefinition inputDefinition : definitions) {
            Object value = inputDefinition.getDefaultValue() == null
                    ? createSampleValue(inputDefinition.getType()) : inputDefinition.getDefaultValue();
            sampleInput.put(inputDefinition.getName(), value);
        }
        evaluate(definition.getRuleCode(), definition.getExpression(), definitions,
                definition.getResultType(), definition.getDecimalScale(), sampleInput);
    }

    /**
     * 校验输入参数名称、类型和重复项。
     *
     * @param definitions 输入参数定义集合
     */
    private void validateDefinitions(List<CalculationInputDefinition> definitions) {
        if (definitions == null) {
            throw new ServiceException("输入参数定义不能为空");
        }
        Set<String> names = new HashSet<>();
        for (CalculationInputDefinition definition : definitions) {
            String name = definition.getName();
            if (name == null || !VARIABLE_NAME_PATTERN.matcher(name).matches()) {
                throw new ServiceException("变量名只能包含字母、数字和下划线，且不能以数字开头");
            }
            if (!names.add(name)) {
                throw new ServiceException("变量名重复：" + name);
            }
            String type = normalizeType(definition.getType());
            if (!INPUT_TYPES.contains(type)) {
                throw new ServiceException("变量 " + name + " 的数据类型不受支持");
            }
            definition.setType(type);
            definition.setDecimalScale(normalizeInputDecimalScale(name, type, definition.getDecimalScale()));
        }
    }

    /**
     * 执行已经解析的表达式。
     *
     * @param ruleCode     规则编码
     * @param expression   表达式
     * @param definitions  输入参数定义集合
     * @param resultType   结果类型
     * @param decimalScale 数字结果小数位数
     * @param input        输入参数
     * @return 计算结果
     */
    private CalculationResult evaluate(String ruleCode, String expression,
                                       List<CalculationInputDefinition> definitions,
                                       String resultType, Integer decimalScale, Map<String, Object> input) {
        validateExpressionText(expression);
        String normalizedResultType = normalizeType(resultType);
        if (!RESULT_TYPES.contains(normalizedResultType)) {
            throw new ServiceException("不支持的返回类型：" + resultType);
        }
        int normalizedDecimalScale = normalizeDecimalScale(normalizedResultType, decimalScale);
        Map<String, Object> environment = buildEnvironment(definitions, input, normalizedDecimalScale);
        long startNanos = System.nanoTime();
        try {
            ExpressionParser parser = new SpelExpressionParser();
            Expression parsedExpression = parser.parseExpression(normalizeFunctions(expression));
            Object rawResult = parsedExpression.getValue(createContext(environment));
            CalculationResult result = new CalculationResult();
            result.setRuleCode(ruleCode);
            result.setResultType(normalizedResultType);
            result.setResult(convertResult(rawResult, normalizedResultType, normalizedDecimalScale));
            result.setElapsedMillis((System.nanoTime() - startNanos) / 1_000_000L);
            return result;
        } catch (ServiceException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ServiceException("公式执行失败：" + rootMessage(exception));
        }
    }

    /**
     * 创建禁止访问类型、构造器和 Spring Bean 的表达式上下文。
     *
     * @param environment 表达式变量
     * @return 受限表达式上下文
     * @throws NoSuchMethodException 白名单函数不存在时抛出
     */
    private StandardEvaluationContext createContext(Map<String, Object> environment) throws NoSuchMethodException {
        StandardEvaluationContext context = new StandardEvaluationContext(environment);
        context.setPropertyAccessors(List.of(new CalculationMapAccessor()));
        context.setMethodResolvers(Collections.emptyList());
        context.setConstructorResolvers(Collections.emptyList());
        context.setTypeLocator(typeName -> {
            throw new ServiceException("公式不允许访问 Java 类型");
        });
        context.setBeanResolver((evaluationContext, beanName) -> {
            throw new ServiceException("公式不允许访问 Spring Bean");
        });
        registerFunction(context, "round", "round", Object.class, Object.class);
        registerFunction(context, "min", "min", Object.class, Object.class);
        registerFunction(context, "max", "max", Object.class, Object.class);
        registerFunction(context, "abs", "abs", Object.class);
        return context;
    }

    /**
     * 注册允许调用的表达式函数。
     *
     * @param context        表达式上下文
     * @param expressionName 表达式函数名
     * @param methodName     Java 方法名
     * @param parameterTypes 方法参数类型
     * @throws NoSuchMethodException 函数方法不存在时抛出
     */
    private void registerFunction(StandardEvaluationContext context, String expressionName, String methodName,
                                  Class<?>... parameterTypes) throws NoSuchMethodException {
        Method method = CalculationExpressionFunctions.class.getMethod(methodName, parameterTypes);
        context.registerFunction(expressionName, method);
    }

    /**
     * 根据定义构建并转换表达式输入变量。
     *
     * @param definitions        输入参数定义集合
     * @param input              原始输入参数
     * @param resultDecimalScale 数字结果小数位数
     * @return 表达式输入变量
     */
    private Map<String, Object> buildEnvironment(List<CalculationInputDefinition> definitions,
                                                 Map<String, Object> input, int resultDecimalScale) {
        Map<String, Object> environment = new HashMap<>();
        for (CalculationInputDefinition definition : definitions) {
            Object value = input.get(definition.getName());
            if (isEmptyValue(value)) {
                value = definition.getDefaultValue();
            }
            if (isEmptyValue(value) && Boolean.TRUE.equals(definition.getRequired())) {
                String label = definition.getLabel() == null || definition.getLabel().isBlank()
                        ? definition.getName() : definition.getLabel();
                throw new ServiceException(label + "不能为空");
            }
            environment.put(definition.getName(), isEmptyValue(value)
                    ? null : convertInput(value, definition, resultDecimalScale));
        }
        return environment;
    }

    /**
     * 将输入值转换为声明的数据类型。
     *
     * @param value              输入值
     * @param definition         输入参数定义
     * @param resultDecimalScale 数字结果小数位数
     * @return 转换后的输入值
     */
    private Object convertInput(Object value, CalculationInputDefinition definition, int resultDecimalScale) {
        try {
            return switch (DataType.valueOf(definition.getType())) {
                case NUMBER -> normalizeNumberInput(value, definition.getDecimalScale(), resultDecimalScale);
                case BOOLEAN -> value instanceof Boolean ? value : Boolean.valueOf(String.valueOf(value));
                case DATE -> value instanceof LocalDate ? value : LocalDate.parse(String.valueOf(value));
                case DATETIME -> value instanceof LocalDateTime ? value
                        : LocalDateTime.parse(String.valueOf(value).replace(' ', 'T'));
                default -> String.valueOf(value);
            };
        } catch (NumberFormatException | DateTimeParseException exception) {
            throw new ServiceException("参数 " + definition.getName() + " 的值不符合 " + definition.getType() + " 类型");
        }
    }

    /**
     * 按输入配置完成舍入后扩展内部计算精度。
     *
     * @param value              原始数字输入
     * @param inputDecimalScale  输入值小数位数
     * @param resultDecimalScale 结果值小数位数
     * @return 可用于表达式计算的数字
     */
    private BigDecimal normalizeNumberInput(Object value, int inputDecimalScale, int resultDecimalScale) {
        BigDecimal decimal = value instanceof BigDecimal number
                ? number : new BigDecimal(String.valueOf(value));
        BigDecimal rounded = decimal.setScale(inputDecimalScale, java.math.RoundingMode.HALF_UP);
        return rounded.setScale(Math.max(Math.max(inputDecimalScale, resultDecimalScale) + 6, 10),
                java.math.RoundingMode.UNNECESSARY);
    }

    /**
     * 将计算值转换为声明的结果类型。
     *
     * @param value        计算值
     * @param resultType   结果类型
     * @param decimalScale 数字结果小数位数
     * @return 转换后的结果
     */
    private Object convertResult(Object value, String resultType, int decimalScale) {
        if (value == null) {
            return null;
        }
        try {
            return switch (DataType.valueOf(resultType)) {
                case NUMBER -> (value instanceof BigDecimal decimal
                        ? decimal : new BigDecimal(String.valueOf(value))).setScale(decimalScale, java.math.RoundingMode.HALF_UP);
                case BOOLEAN -> value instanceof Boolean ? value : Boolean.valueOf(String.valueOf(value));
                default -> String.valueOf(value);
            };
        } catch (NumberFormatException exception) {
            throw new ServiceException("公式结果无法转换为 " + resultType + " 类型");
        }
    }

    /**
     * 校验并标准化数字结果小数位数。
     *
     * @param resultType   结果类型
     * @param decimalScale 配置的小数位数
     * @return 数字结果使用的有效小数位数，非数字结果返回0
     */
    private int normalizeDecimalScale(String resultType, Integer decimalScale) {
        if (!DataType.NUMBER.name().equals(resultType)) {
            return 0;
        }
        int scale = decimalScale == null ? DEFAULT_DECIMAL_SCALE : decimalScale;
        if (scale < 0 || scale > MAX_DECIMAL_SCALE) {
            throw new ServiceException("数字结果小数位数必须在0到10之间");
        }
        return scale;
    }

    /**
     * 校验并标准化数字输入值小数位数。
     *
     * @param inputName    输入参数名称
     * @param inputType    输入参数类型
     * @param decimalScale 配置的小数位数
     * @return 数字输入使用的有效小数位数，非数字输入返回空
     */
    private Integer normalizeInputDecimalScale(String inputName, String inputType, Integer decimalScale) {
        if (!DataType.NUMBER.name().equals(inputType)) {
            return null;
        }
        int scale = decimalScale == null ? DEFAULT_DECIMAL_SCALE : decimalScale;
        if (scale < 0 || scale > MAX_DECIMAL_SCALE) {
            throw new ServiceException("参数 " + inputName + " 的小数位数必须在0到10之间");
        }
        return scale;
    }

    /**
     * 校验表达式长度和禁止语法。
     *
     * @param expression 表达式
     */
    private void validateExpressionText(String expression) {
        if (expression == null || expression.isBlank()) {
            throw new ServiceException("计算表达式不能为空");
        }
        if (expression.length() > 2000) {
            throw new ServiceException("计算表达式不能超过2000个字符");
        }
        if (FORBIDDEN_PATTERN.matcher(expression).find()) {
            throw new ServiceException("公式包含不允许使用的语法");
        }
    }

    /**
     * 为规则校验创建类型匹配的样例值。
     *
     * @param type 输入类型
     * @return 样例值
     */
    private Object createSampleValue(String type) {
        return switch (DataType.valueOf(normalizeType(type))) {
            case NUMBER -> BigDecimal.ONE;
            case BOOLEAN -> Boolean.TRUE;
            case DATE -> LocalDate.of(2026, 1, 1);
            case DATETIME -> LocalDateTime.of(2026, 1, 1, 0, 0);
            default -> "示例";
        };
    }

    /**
     * 将白名单函数转换为标准 SpEL 函数语法。
     *
     * @param expression 原始表达式
     * @return 标准表达式
     */
    private String normalizeFunctions(String expression) {
        return FUNCTION_PATTERN.matcher(expression).replaceAll("#$1(");
    }

    /**
     * 将类型编码转换为大写格式。
     *
     * @param type 类型编码
     * @return 标准类型编码
     */
    private String normalizeType(String type) {
        return type == null ? "" : type.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * 判断输入值是否为空。
     *
     * @param value 输入值
     * @return 是否为空
     */
    private boolean isEmptyValue(Object value) {
        return value == null || value instanceof String text && text.isBlank();
    }

    /**
     * 提取异常链中最具体的错误信息。
     *
     * @param exception 执行异常
     * @return 错误信息
     */
    private String rootMessage(Exception exception) {
        Throwable current = exception;
        List<String> messages = new ArrayList<>();
        while (current != null) {
            if (current.getMessage() != null && !current.getMessage().isBlank()) {
                messages.add(current.getMessage());
            }
            current = current.getCause();
        }
        return messages.isEmpty() ? "未知错误" : messages.get(messages.size() - 1);
    }
}
