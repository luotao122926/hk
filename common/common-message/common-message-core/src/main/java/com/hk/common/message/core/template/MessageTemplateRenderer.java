package com.hk.common.message.core.template;

import com.hk.common.message.core.model.MessageContext;
import com.hk.common.message.core.persistence.domain.MessageTemplate;

import static com.hk.common.message.core.constant.MessageCoreConstants.TRACE_ID;

/**
 * 数据库消息模板渲染器。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public class MessageTemplateRenderer {
    /**
     * 模板占位符正则表达式。
     */
    private static final java.util.regex.Pattern PLACEHOLDER =
            java.util.regex.Pattern.compile("\\$\\{([^{}]+)}");

    /**
     * 渲染模板正文。
     *
     * @param template 模板内容
     * @param payload  业务数据
     * @param context  消息上下文
     * @return 渲染后的内容
     */
    public String render(String template, Object payload, MessageContext context) {
        if (template == null) {
            return null;
        }
        java.util.regex.Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String expression = matcher.group(1).trim();
            Object value = resolve(expression, payload, context);
            matcher.appendReplacement(result, java.util.regex.Matcher.quoteReplacement(
                    value == null ? "" : String.valueOf(value)
            ));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * 渲染消息模板对象。
     *
     * @param template 模板对象
     * @param payload  业务数据
     * @param context  消息上下文
     * @return 渲染后的模板对象
     */
    public MessageTemplate render(MessageTemplate template, Object payload, MessageContext context) {
        if (template == null) {
            return null;
        }
        MessageTemplate rendered = new MessageTemplate();
        rendered.setTemplateCode(template.getTemplateCode());
        rendered.setChannel(template.getChannel());
        rendered.setVersion(template.getVersion());
        rendered.setTitle(render(template.getTitle(), payload, context));
        rendered.setContent(render(template.getContent(), payload, context));
        return rendered;
    }

    /**
     * 解析单个占位符。
     *
     * @param expression 占位符表达式
     * @param payload    业务数据
     * @param context    消息上下文
     * @return 占位符值
     */
    private Object resolve(String expression, Object payload, MessageContext context) {
        String[] parts = expression.split(":", 2);
        String path = parts[0];
        Object value;
        if (path.startsWith("payload.")) {
            value = readPath(payload, path.substring("payload.".length()));
        } else if (path.startsWith("context.")) {
            value = readPath(context, path.substring("context.".length()));
        } else if (path.startsWith("sys.")) {
            value = resolveSystemValue(path.substring("sys.".length()), context);
        } else {
            value = readPath(payload, path);
        }
        if (value instanceof java.time.temporal.TemporalAccessor && parts.length == 2) {
            return java.time.format.DateTimeFormatter.ofPattern(parts[1]).format((java.time.temporal.TemporalAccessor) value);
        }
        return value;
    }

    /**
     * 解析系统级特殊占位符。
     *
     * @param name    系统变量名称
     * @param context 消息上下文
     * @return 系统变量值
     */
    private Object resolveSystemValue(String name, MessageContext context) {
        return switch (name) {
            case "now" -> java.time.LocalDateTime.now();
            case "date" -> java.time.LocalDate.now();
            case "time" -> java.time.LocalTime.now();
            case "uuid" -> java.util.UUID.randomUUID().toString();
            case "userId" -> context == null ? null : context.getUserId();
            case "tenantId" -> context == null ? null : context.getTenantId();
            case TRACE_ID -> context == null ? null : context.getTraceId();
            default -> null;
        };
    }

    /**
     * 读取对象路径值。
     *
     * @param root 根对象
     * @param path 属性路径
     * @return 路径值
     */
    private Object readPath(Object root, String path) {
        Object current = root;
        if (current == null || path == null || path.isBlank()) {
            return current;
        }
        for (String part : path.split("\\.")) {
            if (current == null) {
                return null;
            }
            if (current instanceof java.util.Map<?, ?> map) {
                current = map.get(part);
            } else if (current instanceof java.util.List<?> list && part.matches("\\d+")) {
                int index = Integer.parseInt(part);
                current = index < list.size() ? list.get(index) : null;
            } else {
                try {
                    current = new org.springframework.beans.BeanWrapperImpl(current).getPropertyValue(part);
                } catch (RuntimeException exception) {
                    return null;
                }
            }
        }
        return current;
    }
}
