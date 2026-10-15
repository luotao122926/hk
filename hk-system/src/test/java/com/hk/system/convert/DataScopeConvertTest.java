package com.hk.system.convert;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.SpringUtils;
import com.hk.system.domain.DataScope;
import com.hk.system.domain.DataScopeColumn;
import com.hk.system.domain.dto.DataScopeColumnDTO;
import com.hk.system.domain.dto.DataScopeDTO;
import com.hk.system.domain.vo.DataScopeColumnVO;
import com.hk.system.domain.vo.DataScopeVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import tools.jackson.databind.json.JsonMapper;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 数据权限 MapStruct 转换及 Spring 依赖注入校验。
 *
 * @author hk
 * @date 2026-10-14 16:30:00
 */
class DataScopeConvertTest {

    /**
     * 独立的转换器测试上下文。
     */
    private AnnotationConfigApplicationContext context;

    /**
     * 注入 MapStruct 生成类与项目统一的 JSON 转换 Bean。
     */
    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.registerBean(JsonMapper.class, () -> JsonMapper.builder().build());
        context.register(SpringUtils.class, DataScopeConvertImpl.class, DataScopeColumnConvertImpl.class);
        context.refresh();
    }

    /**
     * 关闭测试上下文，避免保留注册状态。
     */
    @AfterEach
    void tearDown() {
        context.close();
    }

    /**
     * 验证部门标识、状态与审计字段在 DTO、实体及 VO 之间双向转换。
     */
    @Test
    void mapsScopeAndDepartmentIds() {
        DataScopeConvert convert = context.getBean(DataScopeConvert.class);
        DataScopeDTO request = new DataScopeDTO();
        request.setId(1L);
        request.setRoleId(2L);
        request.setScopeName("指定部门");
        request.setDeptIds(List.of(3L, 5L));
        request.setStatus("0");
        request.setRemark("备注");

        DataScope entity = convert.toEntity(request);
        assertEquals("[3,5]", entity.getDeptIds());
        assertEquals("0", entity.getStatus());
        Date created = new Date(1000L);
        entity.setCreateBy("admin");
        entity.setCreateTime(created);
        DataScopeVO view = convert.toVo(entity);
        assertEquals(List.of(3L, 5L), view.getDeptIds());
        assertEquals("admin", view.getCreateBy());
        assertEquals(created, view.getCreateTime());
        assertEquals("备注", view.getRemark());
        assertEquals(List.of(3L, 5L), convert.toDto(entity).getDeptIds());
        assertEquals("[3,5]", convert.toEntityFromVo(view).getDeptIds());

        request.setDeptIds(null);
        assertEquals("[]", convert.toEntity(request).getDeptIds());
    }

    /**
     * 验证条件值和展示标签的 JSON 转换与字段保留。
     */
    @Test
    void mapsColumnValuesAndLabels() {
        DataScopeColumnConvert convert = context.getBean(DataScopeColumnConvert.class);
        DataScopeColumnDTO request = new DataScopeColumnDTO();
        request.setPageId(10L);
        request.setColumnId(11L);
        request.setValueContent(List.of("0", "1"));
        request.setValueLabels(List.of("草稿", "发布"));
        request.setOperator("IN");
        request.setStatus("0");

        DataScopeColumn entity = convert.toEntity(request);
        assertEquals("[\"0\",\"1\"]", entity.getValueContent());
        assertEquals("[\"草稿\",\"发布\"]", entity.getValueLabels());
        DataScopeColumnVO view = convert.toVo(entity);
        assertEquals(List.of("0", "1"), view.getValueContent());
        assertEquals(List.of("草稿", "发布"), view.getValueLabels());
        assertEquals(10L, view.getPageId());
        assertEquals("IN", view.getOperator());
        assertEquals(List.of("0", "1"), convert.toDto(entity).getValueContent());
        assertEquals(entity.getValueContent(), convert.toEntityFromVo(view).getValueContent());
    }

    /**
     * 验证无效 JSON 会拒绝读取，不会变为空授权条件。
     */
    @Test
    void rejectsMalformedJson() {
        DataScopeConvert scopeConvert = context.getBean(DataScopeConvert.class);
        DataScope scope = new DataScope();
        scope.setDeptIds("invalid");
        assertThrows(ServiceException.class, () -> scopeConvert.toVo(scope));

        DataScopeColumnConvert columnConvert = context.getBean(DataScopeColumnConvert.class);
        DataScopeColumn column = new DataScopeColumn();
        column.setValueContent("invalid");
        assertThrows(ServiceException.class, () -> columnConvert.toVo(column));
    }
}
