package com.hk.system.service.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 页面列 API 数据来源参数校验器。
 *
 * @author hk
 * @date 2026-08-20 16:30:00
 */
@Component
public class ColumnDataSourceParamsValidator {

    /**
     * 单个 API 数据来源允许配置的最大参数数量。
     */
    private static final int MAX_PARAM_COUNT = 20;

    /**
     * 参数名称及来源字段允许使用的格式。
     */
    private static final Pattern FIELD_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z0-9_]{0,63}$");

    /**
     * 支持的参数取值来源。
     */
    private static final Set<String> SUPPORTED_SOURCES = Set.of(
            "FIXED", "QUERY_FIELD", "FORM_FIELD", "CONTEXT", "ROUTE");

    /**
     * 禁止由配置覆盖的公共分页参数。
     */
    private static final Set<String> RESERVED_PARAM_NAMES = Set.of("pageNum", "pageSize");

    /**
     * 前端运行上下文允许读取的字段。
     */
    private static final Set<String> CONTEXT_FIELDS = Set.of("systemId", "menuId", "pageId");

    /**
     * 参数配置对象允许出现的属性。
     */
    private static final Set<String> CONFIG_FIELDS = Set.of(
            "name", "source", "sourceField", "value", "required");

    /**
     * 公共 JSON 转换器。
     */
    @Resource
    private ObjectMapper objectMapper;

    /**
     * 校验并规范化 API 数据来源参数配置。
     *
     * @param dataSourceParams 参数配置 JSON
     * @return 规范化后的参数配置，未配置时返回空
     * @throws ServiceException 参数结构或取值不合法时抛出
     */
    public String normalize(String dataSourceParams) {
        if (StringUtils.isBlank(dataSourceParams)) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(dataSourceParams);
            if (!(root instanceof ArrayNode arrayNode)) {
                throw new ServiceException("API 数据来源参数必须为 JSON 数组");
            }
            if (arrayNode.size() > MAX_PARAM_COUNT) {
                throw new ServiceException("API 数据来源参数最多允许配置20项");
            }
            Set<String> names = new HashSet<>();
            for (int index = 0; index < arrayNode.size(); index++) {
                validateParam(arrayNode.get(index), index, names);
            }
            return objectMapper.writeValueAsString(root);
        } catch (JsonProcessingException exception) {
            throw new ServiceException("API 数据来源参数不是有效的 JSON");
        }
    }

    /**
     * 校验单项参数配置。
     *
     * @param node  参数配置节点
     * @param index 参数配置序号
     * @param names 已使用参数名称集合
     * @throws ServiceException 参数配置不合法时抛出
     */
    private void validateParam(JsonNode node, int index, Set<String> names) {
        int displayIndex = index + 1;
        if (!(node instanceof ObjectNode objectNode)) {
            throw new ServiceException("第" + displayIndex + "项 API 参数必须为 JSON 对象");
        }
        validateConfigFields(objectNode, displayIndex);
        String name = requiredText(objectNode, "name", displayIndex);
        if (!FIELD_PATTERN.matcher(name).matches()) {
            throw new ServiceException("第" + displayIndex + "项 API 参数名称格式不正确");
        }
        if (RESERVED_PARAM_NAMES.contains(name)) {
            throw new ServiceException("API 参数不能覆盖公共分页参数: " + name);
        }
        if (!names.add(name)) {
            throw new ServiceException("API 参数名称不能重复: " + name);
        }
        String source = requiredText(objectNode, "source", displayIndex).toUpperCase(Locale.ROOT);
        if (!SUPPORTED_SOURCES.contains(source)) {
            throw new ServiceException("第" + displayIndex + "项 API 参数来源不受支持");
        }
        objectNode.put("source", source);
        if ("FIXED".equals(source)) {
            validateFixedValue(objectNode, displayIndex);
        } else {
            validateSourceField(objectNode, source, displayIndex);
        }
        JsonNode required = objectNode.get("required");
        if (required != null && !required.isNull() && !required.isBoolean()) {
            throw new ServiceException("第" + displayIndex + "项 API 参数的必填标识必须为布尔值");
        }
    }

    /**
     * 校验配置对象不存在未支持的属性。
     *
     * @param node         配置对象
     * @param displayIndex 展示序号
     * @throws ServiceException 存在未知属性时抛出
     */
    private void validateConfigFields(ObjectNode node, int displayIndex) {
        Iterator<String> fields = node.fieldNames();
        while (fields.hasNext()) {
            String field = fields.next();
            if (!CONFIG_FIELDS.contains(field)) {
                throw new ServiceException("第" + displayIndex + "项 API 参数包含未知属性: " + field);
            }
        }
    }

    /**
     * 读取必填文本属性。
     *
     * @param node         配置对象
     * @param field        属性名称
     * @param displayIndex 展示序号
     * @return 去除首尾空白后的文本
     * @throws ServiceException 属性缺失或类型不正确时抛出
     */
    private String requiredText(ObjectNode node, String field, int displayIndex) {
        JsonNode value = node.get(field);
        if (value == null || !value.isTextual() || StringUtils.isBlank(value.asText())) {
            throw new ServiceException("第" + displayIndex + "项 API 参数的" + field + "不能为空");
        }
        String normalized = value.asText().trim();
        node.put(field, normalized);
        return normalized;
    }

    /**
     * 校验固定参数值仅使用基础 JSON 类型。
     *
     * @param node         配置对象
     * @param displayIndex 展示序号
     * @throws ServiceException 固定值缺失或类型不合法时抛出
     */
    private void validateFixedValue(ObjectNode node, int displayIndex) {
        JsonNode value = node.get("value");
        if (value == null || value.isNull() || value.isContainerNode()) {
            throw new ServiceException("第" + displayIndex + "项固定 API 参数必须配置基础类型值");
        }
        node.remove("sourceField");
    }

    /**
     * 校验动态参数的来源字段。
     *
     * @param node         配置对象
     * @param source       参数来源
     * @param displayIndex 展示序号
     * @throws ServiceException 来源字段格式或上下文字段不合法时抛出
     */
    private void validateSourceField(ObjectNode node, String source, int displayIndex) {
        String sourceField = requiredText(node, "sourceField", displayIndex);
        if (!FIELD_PATTERN.matcher(sourceField).matches()) {
            throw new ServiceException("第" + displayIndex + "项 API 参数来源字段格式不正确");
        }
        if ("CONTEXT".equals(source) && !CONTEXT_FIELDS.contains(sourceField)) {
            throw new ServiceException("API 上下文参数仅支持 systemId、menuId、pageId");
        }
        node.remove("value");
    }
}
