package com.hk.system.permission.convert;

import com.hk.common.core.config.JacksonAutoConfiguration;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.SpringUtils;
import com.hk.system.permission.domain.DataScope;
import com.hk.system.permission.domain.DataScopeColumn;
import com.hk.system.permission.domain.dto.DataScopeColumnDTO;
import com.hk.system.permission.domain.dto.DataScopeDTO;
import com.hk.system.permission.domain.vo.DataScopeColumnVO;
import com.hk.system.permission.domain.vo.DataScopeVO;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证精简后的真实转换器保留规则存储、前端反显和非法配置校验。
 *
 * @author hk
 * @date 2026-11-04 18:00:00
 */
class DataScopeConvertTest {

    /**
     * 使用公共 Jackson 配置校验主从规则的集合转换，完成后恢复静态容器引用。
     */
    @Test
    void preservesStorageAndDisplayMappings() {
        Object previousFactory = ReflectionTestUtils.getField(SpringUtils.class, "beanFactory");
        try {
            new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration.class,
                            org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration.class))
                    .run(context -> {
                        new SpringUtils().postProcessBeanFactory(context.getSourceApplicationContext().getBeanFactory());
                        DataScopeConvert scopes = Mappers.getMapper(DataScopeConvert.class);
                        DataScopeColumnConvert columns = Mappers.getMapper(DataScopeColumnConvert.class);
                        DataScopeDTO request = new DataScopeDTO();
                        request.setRoleId(11L);
                        request.setScopeName("部门与发布状态");
                        request.setDataScope("2");
                        request.setDeptIds(List.of(10L, 20L));
                        request.setIncludeChildren(true);
                        request.setStatus("0");
                        DataScope entity = scopes.toEntity(request);
                        DataScopeVO view = scopes.toVo(entity);
                        assertEquals(11L, view.getRoleId());
                        assertEquals(request.getScopeName(), view.getScopeName());
                        assertEquals(request.getDataScope(), view.getDataScope());
                        assertEquals(request.getDeptIds(), view.getDeptIds());
                        assertEquals(request.getIncludeChildren(), view.getIncludeChildren());
                        assertEquals(request.getStatus(), view.getStatus());

                        DataScopeColumnDTO condition = new DataScopeColumnDTO();
                        condition.setPageId(30L);
                        condition.setColumnId(40L);
                        condition.setFieldCode("status");
                        condition.setDataType("ENUM");
                        condition.setOperator("IN");
                        condition.setValueType("FIXED");
                        condition.setValueContent(List.of("0", "1"));
                        condition.setValueLabels(List.of("启用", "停用"));
                        condition.setStatus("0");
                        DataScopeColumn child = columns.toEntity(condition);
                        List<DataScopeColumnVO> children = columns.toVoList(List.of(child));
                        assertEquals(1, children.size());
                        DataScopeColumnVO childView = children.get(0);
                        assertEquals(condition.getPageId(), childView.getPageId());
                        assertEquals(condition.getColumnId(), childView.getColumnId());
                        assertEquals(condition.getFieldCode(), childView.getFieldCode());
                        assertEquals(condition.getDataType(), childView.getDataType());
                        assertEquals(condition.getOperator(), childView.getOperator());
                        assertEquals(condition.getValueType(), childView.getValueType());
                        assertEquals(condition.getValueContent(), childView.getValueContent());
                        assertEquals(condition.getValueLabels(), childView.getValueLabels());
                        assertEquals(condition.getStatus(), childView.getStatus());
                        entity.setDeptIds("invalid");
                        child.setValueContent("invalid");
                        assertThrows(ServiceException.class, () -> scopes.toVo(entity));
                        assertThrows(ServiceException.class, () -> columns.toVo(child));
                    });
        } finally {
            ReflectionTestUtils.setField(SpringUtils.class, "beanFactory", previousFactory);
        }
    }
}
