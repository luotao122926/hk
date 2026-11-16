package com.hk.basicdata.routing.service.impl;

import com.hk.basicdata.routing.convert.RoutingResourcePoolConvert;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hk.basicdata.routing.domain.RoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.RoutingResourcePoolDTO;
import com.hk.basicdata.routing.domain.vo.RoutingResourcePoolVO;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import com.hk.basicdata.routing.mapper.RoutingResourcePoolMapper;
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
 * 验证工序资源池关联新增修改时的组合校验、工序引用和默认主键语义及主备约束。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
class RoutingResourcePoolServiceImplTest {

    /**
     * 校验资源工厂。
     */
    private ValidatorFactory factory;

    /**
     * 真实业务服务，持久化方法使用替身隔离。
     */
    private RoutingResourcePoolServiceImpl service;

    /**
     * 工序资源池组合查询替身。
     */
    private RoutingResourcePoolMapper mapper;

    /**
     * 工序查询替身。
     */
    private RoutingMapper routings;

    /**
     * 资源池查询替身。
     */
    private ResourcePoolMapper pools;

    /**
     * 创建真实字段校验和转换链路。
     */
    @BeforeEach
    void prepare() {
        factory = Validation.buildDefaultValidatorFactory();
        service = spy(new RoutingResourcePoolServiceImpl());
        mapper = mock(RoutingResourcePoolMapper.class);
        routings = mock(RoutingMapper.class);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "routingMapper", routings);
        ReflectionTestUtils.setField(service, "routingResourcePoolConvert", Mappers.getMapper(RoutingResourcePoolConvert.class));
        ReflectionTestUtils.setField(service, "validator", factory.getValidator());
        doReturn(true).when(service).save(any(RoutingResourcePool.class));
        doReturn(true).when(service).updateById(any(RoutingResourcePool.class));
        var routing = new Routing();
        routing.setId(11L);
        routing.setRoutingCode("R01");
        routing.setRoutingName("切割");
        when(routings.selectById(11L)).thenReturn(routing);
        pools = mock(ResourcePoolMapper.class);
        ReflectionTestUtils.setField(service, "resourcePoolMapper", pools);
        var pool = new ResourcePool();
        pool.setId(21L);
        pool.setPoolCode("P01");
        pool.setPoolName("主用池");
        when(pools.selectOne(any(Wrapper.class))).thenReturn(pool);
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
        assertTrue(service.insertRoutingResourcePool(dto));
        verify(service).save(argThat(item -> item.getId() == null && "R01".equals(item.getRoutingCode())
                && "切割".equals(item.getRoutingName()) && "0".equals(item.getStatus())
                && Long.valueOf(21L).equals(item.getPoolId()) && "主用池".equals(item.getPoolName())));
    }

    /**
     * 重复工序资源池组合及不存在的工序均拒绝保存。
     */
    @Test
    void rejectsDuplicatePositionAndMissingOperation() {
        var existing = new RoutingResourcePoolVO();
        existing.setId(77L);
        when(mapper.selectByRoutingAndPool(any())).thenReturn(existing);
        assertThrows(ServiceException.class, () -> service.insertRoutingResourcePool(row()));
        when(mapper.selectByRoutingAndPool(any())).thenReturn(null);
        when(routings.selectById(11L)).thenReturn(null);
        assertThrows(ServiceException.class, () -> service.insertRoutingResourcePool(row()));
        verify(service, never()).save(any(RoutingResourcePool.class));
    }

    /**
     * 更新允许保留自身唯一组合，但不存在的记录不能转为新增。
     */
    @Test
    void updatesOwnPositionAndRejectsMissingRecord() {
        var dto = row();
        dto.setId(77L);
        var original = new RoutingResourcePool();
        original.setId(77L);
        original.setStatus("1");
        var existing = new RoutingResourcePoolVO();
        existing.setId(77L);
        doReturn(original).when(service).getById(77L);
        when(mapper.selectByRoutingAndPool(any())).thenReturn(existing);
        assertTrue(service.updateRoutingResourcePool(dto));
        verify(service).updateById(argThat(item -> Long.valueOf(77L).equals(item.getId()) && "1".equals(item.getStatus())));
        dto.setId(88L);
        doReturn(null).when(service).getById(88L);
        assertThrows(ServiceException.class, () -> service.updateRoutingResourcePool(dto));
    }

    /**
     * 无效资源池及非法主备枚举拒绝保存。
     */
    @Test
    void rejectsMissingPoolAndInvalidPriority() {
        when(pools.selectOne(any(Wrapper.class))).thenReturn(null);
        assertThrows(ServiceException.class, () -> service.insertRoutingResourcePool(row()));
        var dto = row();
        dto.setPriorityFlag("OTHER");
        assertThrows(ServiceException.class, () -> service.insertRoutingResourcePool(dto));
        verify(service, never()).save(any(RoutingResourcePool.class));
    }

    /**
     * 构造引用有效工序的请求。
     *
     * @return 工序资源池关联请求
     */
    private RoutingResourcePoolDTO row() {
        var dto = new RoutingResourcePoolDTO();
        dto.setPoolCode("P01");
        dto.setPriorityFlag("MAIN");
        dto.setRoutingId(11L);
        return dto;
    }
}
