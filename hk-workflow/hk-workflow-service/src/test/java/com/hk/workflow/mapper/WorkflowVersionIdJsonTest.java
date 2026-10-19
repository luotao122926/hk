package com.hk.workflow.mapper;

import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;
import com.hk.workflow.domain.vo.WorkflowProcessVersionVO;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 工作流雪花标识的接口序列化精度回归测试。
 *
 * @author hk
 * @date 2026-10-08 17:00:00
 */
class WorkflowVersionIdJsonTest {

    /**
     * 超出 JavaScript 安全整数范围的真实长度标识。
     */
    private static final Long SNOWFLAKE_ID = 1976259152535138305L;

    /**
     * 验证已发布流程的定义标识按字符串返回，版本号仍是数字。
     */
    @Test
    void shouldSerializeProcessBindingsWithoutPrecisionLoss() {
        var process = new WorkflowProcessVersionVO();
        process.setId(SNOWFLAKE_ID);
        process.setDefinitionId(SNOWFLAKE_ID - 1);
        process.setVersionNo(3);
        var json = JsonMapper.builder().build().valueToTree(process);
        assertTrue(json.get("id").isString());
        assertEquals(SNOWFLAKE_ID.toString(), json.get("id").asString());
        assertEquals(String.valueOf(SNOWFLAKE_ID - 1), json.get("definitionId").asString());
        assertTrue(json.get("versionNo").isNumber());
    }

    /**
     * 验证业务定义标识按字符串返回。
     */
    @Test
    void shouldSerializeDefinitionIdsAsStrings() {
        var mapper = JsonMapper.builder().build();
        var definition = new WorkflowBusinessDefinitionVO();
        definition.setId(SNOWFLAKE_ID - 1);
        var definitionJson = mapper.valueToTree(definition);
        assertTrue(definitionJson.get("id").isString());
        assertEquals(String.valueOf(SNOWFLAKE_ID - 1), definitionJson.get("id").asString());
    }

    /**
     * 验证字符串定义标识可准确反序列化到现有 Long 请求字段。
     */
    @Test
    void shouldAcceptStringIdsInExistingDraftRequest() {
        var dto = JsonMapper.builder().build().readValue(
                "{\"definitionId\":\"" + SNOWFLAKE_ID + "\"}", WorkflowProcessVersionDTO.class);
        assertEquals(SNOWFLAKE_ID, dto.getDefinitionId());
    }
}
