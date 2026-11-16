package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.RoutingStepConvert;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.vo.RoutingStepVO;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import com.hk.basicdata.routing.mapper.RoutingStepMapper;
import com.hk.common.core.exception.ServiceException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 验证路径步骤新增修改时的位置校验、工序引用和默认主键语义。
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
class RoutingStepServiceImplTest {

    /**
     * 校验资源工厂。
     */
    private ValidatorFactory factory;

    /**
     * 真实业务服务，持久化方法使用替身隔离。
     */
    private RoutingStepServiceImpl service;

    /**
     * 路径位置查询替身。
     */
    private RoutingStepMapper mapper;

    /**
     * 工序查询替身。
     */
    private RoutingMapper routings;

    /**
     * 创建真实字段校验和转换链路。
     */
    @BeforeEach
    void prepare() {
        factory = Validation.buildDefaultValidatorFactory();
        service = spy(new RoutingStepServiceImpl());
        mapper = mock(RoutingStepMapper.class);
        routings = mock(RoutingMapper.class);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "routingMapper", routings);
        ReflectionTestUtils.setField(service, "routingStepConvert", Mappers.getMapper(RoutingStepConvert.class));
        ReflectionTestUtils.setField(service, "validator", factory.getValidator());
        doReturn(true).when(service).save(any(RoutingStep.class));
        doReturn(true).when(service).updateById(any(RoutingStep.class));
        var routing = new Routing();
        routing.setId(11L);
        routing.setRoutingCode("R01");
        routing.setRoutingName("切割");
        when(routings.selectById(11L)).thenReturn(routing);
    }

    /**
     * 释放校验资源。
     */
    @AfterEach
    void close() {
        factory.close();
    }

    /**
     * 新增忽略传入主键，并采用真实工序快照及默认状态。
     */
    @Test
    void createsWithDefaultIdAndAuthoritativeOperationSnapshot() {
        var dto = row();
        dto.setId(99L);
        dto.setRoutingCode("伪造编码");
        dto.setRoutingName("伪造名称");
        assertTrue(service.insertRoutingStep(dto));
        verify(service).save(argThat(item -> item.getId() == null && "R01".equals(item.getRoutingCode())
                && "切割".equals(item.getRoutingName()) && "0".equals(item.getStatus())));
    }

    /**
     * 重复路径位置及不存在的工序均拒绝保存。
     */
    @Test
    void rejectsDuplicatePositionAndMissingOperation() {
        var existing = new RoutingStepVO();
        existing.setId(77L);
        when(mapper.selectByPathAndSequence(any())).thenReturn(existing);
        assertThrows(ServiceException.class, () -> service.insertRoutingStep(row()));
        when(mapper.selectByPathAndSequence(any())).thenReturn(null);
        when(routings.selectById(11L)).thenReturn(null);
        assertThrows(ServiceException.class, () -> service.insertRoutingStep(row()));
        verify(service, never()).save(any(RoutingStep.class));
    }

    /**
     * 更新允许保留自身唯一位置，但不存在的记录不能转为新增。
     */
    @Test
    void updatesOwnPositionAndRejectsMissingRecord() {
        var dto = row();
        dto.setId(77L);
        var original = new RoutingStep();
        original.setId(77L);
        original.setStatus("1");
        var existing = new RoutingStepVO();
        existing.setId(77L);
        doReturn(original).when(service).getById(77L);
        when(mapper.selectByPathAndSequence(any())).thenReturn(existing);
        assertTrue(service.updateRoutingStep(dto));
        verify(service).updateById(argThat(item -> Long.valueOf(77L).equals(item.getId()) && "1".equals(item.getStatus())));
        dto.setId(88L);
        doReturn(null).when(service).getById(88L);
        assertThrows(ServiceException.class, () -> service.updateRoutingStep(dto));
    }

    /**
     * 构造引用有效工序的请求。
     *
     * @return 路径步骤请求
     */
    private RoutingStepDTO row() {
        var dto = new RoutingStepDTO();
        dto.setRoutingStepCode("P01");
        dto.setSeqNo(1);
        dto.setRoutingId(11L);
        return dto;
    }
}
