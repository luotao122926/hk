package com.hk.integration.service.impl;

import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.dto.IntegrationApiDefinitionDTO;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationOperationType;
import com.hk.integration.enums.IntegrationParameterPosition;
import com.hk.integration.mapper.IntegrationApiDefinitionMapper;
import com.hk.integration.model.request.IntegrationAssembledRequest;
import com.hk.integration.service.IntegrationApiDefinitionService;
import jakarta.annotation.Resource;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 第三方接口定义服务实现。
 *
 * @author hk
 * @date 2026-08-04 09:41:34
 */
public class IntegrationApiDefinitionServiceImpl
        extends BatchServiceImpl<IntegrationApiDefinitionMapper, IntegrationApiDefinition>
        implements IntegrationApiDefinitionService {

    /**
     * 完整参数占位符匹配规则。
     */
    private static final Pattern COMPLETE_PLACEHOLDER_PATTERN = Pattern.compile("^\\$\\{([^}]+)}$");
    /**
     * 参数占位符匹配规则。
     */
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\$\\{([^}]+)}");
    /**
     * 第三方接口定义数据层。
     */
    @Resource
    private IntegrationApiDefinitionMapper apiDefinitionMapper;

    /**
     * 根据查询条件查询第三方接口定义列表。
     *
     * @param query 查询条件
     * @return 第三方接口定义列表
     */
    @Override
    public List<IntegrationApiDefinition> selectIntegrationApiDefinitionList(IntegrationApiDefinitionDTO query) {
        return apiDefinitionMapper.selectIntegrationApiDefinitionList(query);
    }

    /**
     * 根据系统编码、接口编码和调用方向查询默认主动获取接口定义。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode     第三方接口编码
     * @param direction   接口调用方向
     * @return 接口定义信息
     */
    @Override
    public Optional<IntegrationApiDefinition> findByCode(
            String channelCode,
            String apiCode,
            IntegrationDirection direction) {
        return findByCode(channelCode, apiCode, direction, IntegrationOperationType.PULL);
    }

    /**
     * 根据系统编码、接口编码、调用方向和操作类型查询接口定义。
     *
     * @param channelCode   第三方系统编码
     * @param apiCode       第三方接口编码
     * @param direction     接口调用方向
     * @param operationType 主动访问操作类型
     * @return 接口定义信息
     */
    @Override
    public Optional<IntegrationApiDefinition> findByCode(
            String channelCode,
            String apiCode,
            IntegrationDirection direction,
            IntegrationOperationType operationType) {
        return Optional.ofNullable(apiDefinitionMapper.selectByCode(
                channelCode,
                apiCode,
                direction,
                operationType));
    }

    /**
     * 查询指定第三方系统下全部启用的主动获取接口定义。
     *
     * @param channelCode 第三方系统编码
     * @return 按执行顺序排序后的主动获取接口定义列表
     */
    @Override
    public List<IntegrationApiDefinition> findOutboundApis(String channelCode) {
        return apiDefinitionMapper.selectOutboundApis(channelCode);
    }

    /**
     * 根据第三方接口定义构建请求参数。
     *
     * @param definition 接口定义
     * @param parameters 业务参数
     * @param batchData  当前推送批次数据
     * @param batchNo    当前批次序号
     * @param batchSize  当前单批数量
     * @return 构建后的请求参数
     */
    @Override
    public IntegrationAssembledRequest buildRequest(
            IntegrationApiDefinition definition,
            Map<String, Object> parameters,
            List<?> batchData,
            Integer batchNo,
            Integer batchSize) {
        Map<String, Object> values = new LinkedHashMap<>();
        if (parameters != null) {
            values.putAll(parameters);
        }
        values.put("batchData", batchData);

        IntegrationAssembledRequest request = new IntegrationAssembledRequest();
        request.setHeaders(resolveHeaders(definition.getRequestHeaderParams(), values));
        request.setBody(resolveMap(definition.getRequestBodyParams(), values));
        appendBatchParameters(definition, request, batchNo, batchSize);
        return request;
    }

    /**
     * 解析请求头参数模板。
     *
     * @param template 请求头参数模板
     * @param values   参数值
     * @return 请求头参数
     */
    private Map<String, String> resolveHeaders(Map<String, Object> template, Map<String, Object> values) {
        Map<String, String> headers = new LinkedHashMap<>();
        if (template == null) {
            return headers;
        }
        template.forEach((key, value) -> {
            Object resolved = resolveValue(value, values);
            if (resolved != null) {
                headers.put(key, String.valueOf(resolved));
            }
        });
        return headers;
    }

    /**
     * 解析请求体参数模板。
     *
     * @param template 请求体参数模板
     * @param values   参数值
     * @return 请求体参数
     */
    private Map<String, Object> resolveMap(Map<String, Object> template, Map<String, Object> values) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (template == null) {
            return result;
        }
        template.forEach((key, value) -> result.put(key, resolveValue(value, values)));
        return result;
    }

    /**
     * 递归解析模板参数值。
     *
     * @param value  模板参数值
     * @param values 参数值集合
     * @return 解析后的参数值
     */
    private Object resolveValue(Object value, Map<String, Object> values) {
        if (value instanceof Map<?, ?> sourceMap) {
            Map<String, Object> targetMap = new LinkedHashMap<>();
            sourceMap.forEach((key, mapValue) -> targetMap.put(String.valueOf(key), resolveValue(mapValue, values)));
            return targetMap;
        }
        if (value instanceof List<?> sourceList) {
            List<Object> targetList = new ArrayList<>();
            sourceList.forEach(item -> targetList.add(resolveValue(item, values)));
            return targetList;
        }
        if (!(value instanceof String text)) {
            return value;
        }
        Matcher completeMatcher = COMPLETE_PLACEHOLDER_PATTERN.matcher(text);
        if (completeMatcher.matches()) {
            return findValue(values, completeMatcher.group(1));
        }
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(text);
        StringBuffer resolvedText = new StringBuffer();
        while (matcher.find()) {
            Object replacement = findValue(values, matcher.group(1));
            matcher.appendReplacement(
                    resolvedText,
                    Matcher.quoteReplacement(replacement == null ? "" : String.valueOf(replacement)));
        }
        matcher.appendTail(resolvedText);
        return resolvedText.toString();
    }

    /**
     * 根据点分隔路径读取嵌套参数值。
     *
     * @param values 参数值集合
     * @param path   参数路径
     * @return 参数值，不存在时返回空
     */
    private Object findValue(Map<String, Object> values, String path) {
        Object current = values;
        for (String part : path.split("\\.")) {
            if (!(current instanceof Map<?, ?> currentMap)) {
                return null;
            }
            current = currentMap.get(part);
        }
        return current;
    }

    /**
     * 根据配置将分批参数写入请求头或请求体。
     *
     * @param definition 接口定义
     * @param request    构建后的请求参数
     * @param batchNo    当前批次序号
     * @param batchSize  当前单批数量
     */
    private void appendBatchParameters(
            IntegrationApiDefinition definition,
            IntegrationAssembledRequest request,
            Integer batchNo,
            Integer batchSize) {
        if (!definition.isBatchEnabled() || batchNo == null || batchSize == null) {
            return;
        }
        if (IntegrationParameterPosition.HEADER == definition.getBatchParamPosition()) {
            request.getHeaders().put(definition.getBatchNoParam(), String.valueOf(batchNo));
            request.getHeaders().put(definition.getBatchSizeParam(), String.valueOf(batchSize));
            return;
        }
        if (IntegrationParameterPosition.QUERY == definition.getBatchParamPosition()) {
            request.getQueries().put(definition.getBatchNoParam(), String.valueOf(batchNo));
            request.getQueries().put(definition.getBatchSizeParam(), String.valueOf(batchSize));
            return;
        }
        request.getBody().put(definition.getBatchNoParam(), batchNo);
        request.getBody().put(definition.getBatchSizeParam(), batchSize);
    }
}
