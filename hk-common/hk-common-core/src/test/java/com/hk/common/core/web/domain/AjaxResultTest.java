package com.hk.common.core.web.domain;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 统一操作响应结果序列化测试。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
class AjaxResultTest {

    /**
     * 验证泛型数据能够按声明类型完成反序列化。
     *
     * @throws Exception JSON 转换失败时抛出
     */
    @Test
    void deserializesGenericDataToDeclaredType() throws Exception {
        JsonMapper jsonMapper = JsonMapper.builder().build();
        JavaType resultType = jsonMapper.getTypeFactory()
                .constructParametricType(AjaxResult.class, SampleData.class);

        AjaxResult<SampleData> result = jsonMapper.readValue(
                "{\"code\":200,\"msg\":\"Success\",\"data\":{\"name\":\"sample-log\"}}",
                resultType);

        assertThat(result.getData()).isInstanceOf(SampleData.class);
        assertThat(result.getData().getName()).isEqualTo("sample-log");
    }

    /**
     * 验证历史扩展属性仍以 JSON 顶层字段输出。
     *
     * @throws Exception JSON 转换失败时抛出
     */
    @Test
    void serializesExtensionAttributesAtTopLevel() throws Exception {
        JsonMapper jsonMapper = JsonMapper.builder().build();
        AjaxResult<String> result = AjaxResult.ok("payload");
        result.put("traceId", "trace-1");

        String json = jsonMapper.writeValueAsString(result);

        assertThat(json).contains("\"code\":200");
        assertThat(json).contains("\"data\":\"payload\"");
        assertThat(json).contains("\"traceId\":\"trace-1\"");
        assertThat(json).doesNotContain("extensionAttributes");
        assertThat(json).doesNotContain("\"success\"");
    }

    /**
     * 验证未知顶层字段能够作为扩展属性读入。
     *
     * @throws Exception JSON 转换失败时抛出
     */
    @Test
    void deserializesUnknownTopLevelAttributes() throws Exception {
        JsonMapper jsonMapper = JsonMapper.builder().build();

        AjaxResult<?> result = jsonMapper.readValue(
                "{\"code\":200,\"msg\":\"操作成功\",\"traceId\":\"trace-2\"}",
                AjaxResult.class);

        assertThat(result.get("traceId")).isEqualTo("trace-2");
    }

    /**
     * 泛型反序列化测试数据。
     */
    public static class SampleData {

        /**
         * 数据名称。
         */
        private String name;

        /**
         * 获取数据名称。
         *
         * @return 数据名称
         */
        public String getName() {
            return name;
        }

        /**
         * 设置数据名称。
         *
         * @param name 数据名称
         */
        public void setName(String name) {
            this.name = name;
        }
    }
}
