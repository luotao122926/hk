package com.hk.workflow.mapper;

import com.hk.workflow.domain.dto.WorkflowProcessVersionDTO;
import com.hk.workflow.domain.vo.WorkflowBusinessDefinitionVO;
import com.hk.workflow.domain.vo.WorkflowFormVersionVO;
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
     * 验证已发布流程的表单绑定标识按字符串返回，版本号仍是数字。
     */
    @Test
    void shouldSerializeProcessBindingsWithoutPrecisionLoss() {
        var process = new WorkflowProcessVersionVO();
        process.setId(SNOWFLAKE_ID);
        process.setDefinitionId(SNOWFLAKE_ID - 1);
        process.setFormVersionId(SNOWFLAKE_ID - 2);
        process.setVersionNo(3);
        var json = JsonMapper.builder().build().valueToTree(process);
        assertTrue(json.get("id").isString());
        assertEquals(SNOWFLAKE_ID.toString(), json.get("id").asString());
        assertEquals(String.valueOf(SNOWFLAKE_ID - 1), json.get("definitionId").asString());
        assertTrue(json.get("formVersionId").isString());
        assertEquals(String.valueOf(SNOWFLAKE_ID - 2), json.get("formVersionId").asString());
        assertTrue(json.get("versionNo").isNumber());
    }

    /**
     * 验证表单、流程定义的关联标识格式一致。
     */
    @Test
    void shouldSerializeFormAndDefinitionIdsAsStrings() {
        var mapper = JsonMapper.builder().build();
        var form = new WorkflowFormVersionVO();
        form.setId(SNOWFLAKE_ID);
        form.setDefinitionId(SNOWFLAKE_ID - 1);
        var definition = new WorkflowBusinessDefinitionVO();
        definition.setId(SNOWFLAKE_ID - 1);
        var formJson = mapper.valueToTree(form);
        assertTrue(formJson.get("id").isString());
        assertTrue(formJson.get("definitionId").isString());
        assertEquals(formJson.get("definitionId"), mapper.valueToTree(definition).get("id"));
    }

    /**
     * 验证字符串标识可准确反序列化到现有 Long 请求字段。
     */
    @Test
    void shouldAcceptStringIdsInExistingDraftRequest() {
        var dto = JsonMapper.builder().build().readValue(
                "{\"formVersionId\":\"" + SNOWFLAKE_ID + "\"}", WorkflowProcessVersionDTO.class);
        assertEquals(SNOWFLAKE_ID, dto.getFormVersionId());
    }
}
