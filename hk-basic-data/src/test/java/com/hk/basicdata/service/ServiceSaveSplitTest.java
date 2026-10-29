package com.hk.basicdata.service;

import com.hk.basicdata.convert.ResourceConvert;
import com.hk.basicdata.domain.Resource;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.dto.ResourceDTO;
import com.hk.basicdata.mapper.ResourcePoolMapper;
import com.hk.basicdata.service.impl.ResourceServiceImpl;
import com.hk.common.core.exception.ServiceException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 新增与更新拆分后的主键、状态及编码唯一性边界测试。
 *
 * @author hk
 * @date 2026-10-29 11:00:00
 */
class ServiceSaveSplitTest {

    /**
     * 新增忽略外部主键、校验唯一编码，并填充真实关联与默认状态。
     */
    @Test
    void insertsWithGeneratedIdAndValidatedReferences() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ResourcePoolMapper pools = mock(ResourcePoolMapper.class);
            ResourcePool pool = new ResourcePool();
            pool.setId(2L);
            pool.setPoolCode("POOL");
            pool.setPoolName("资源池");
            when(pools.selectOne(any())).thenReturn(pool);
            ResourceServiceImpl service = spy(new ResourceServiceImpl());
            ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(ResourceConvert.class));
            ReflectionTestUtils.setField(service, "referenceMapper", pools);
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            doReturn(0L).when(service).count(any());
            doReturn(true).when(service).save(any(Resource.class));
            ResourceDTO dto = request();
            dto.setId(999L);
            assertTrue(service.insertResource(dto));
            ArgumentCaptor<Resource> saved = ArgumentCaptor.forClass(Resource.class);
            verify(service).save(saved.capture());
            assertNull(saved.getValue().getId());
            assertEquals("0", saved.getValue().getStatus());
            assertEquals(2L, saved.getValue().getPoolId());
            assertEquals("资源池", saved.getValue().getPoolName());
            verify(service).count(any());
            verify(service, never()).getById(any());
            verify(service, never()).updateById(any(Resource.class));
        }
    }

    /**
     * 更新保留原状态，编码不变时跳过唯一性查询，记录不存在时禁止写入。
     */
    @Test
    void updatesOnlyExistingRecordsAndSkipsUnchangedCodeChecks() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            ResourcePoolMapper pools = mock(ResourcePoolMapper.class);
            ResourcePool pool = new ResourcePool();
            pool.setId(2L);
            pool.setPoolCode("POOL");
            when(pools.selectOne(any())).thenReturn(pool);
            ResourceServiceImpl service = spy(new ResourceServiceImpl());
            ReflectionTestUtils.setField(service, "converter", Mappers.getMapper(ResourceConvert.class));
            ReflectionTestUtils.setField(service, "referenceMapper", pools);
            ReflectionTestUtils.setField(service, "validator", factory.getValidator());
            Resource original = new Resource();
            original.setId(3L);
            original.setResourceCode("RES");
            original.setStatus("1");
            doReturn(original).when(service).getById(3L);
            doReturn(true).when(service).updateById(any(Resource.class));
            ResourceDTO dto = request();
            dto.setId(3L);
            assertTrue(service.updateResource(dto));
            ArgumentCaptor<Resource> updated = ArgumentCaptor.forClass(Resource.class);
            verify(service).updateById(updated.capture());
            assertEquals(3L, updated.getValue().getId());
            assertEquals("1", updated.getValue().getStatus());
            verify(service, never()).count(any());
            verify(service, never()).save(any(Resource.class));
            dto.setId(null);
            assertThrows(ServiceException.class, () -> service.updateResource(dto));
            verify(pools, times(1)).selectOne(any());
            verify(service, times(1)).updateById(any(Resource.class));
        }
    }

    /**
     * 构造有效资源请求。
     *
     * @return 资源请求
     */
    private ResourceDTO request() {
        ResourceDTO dto = new ResourceDTO();
        dto.setResourceCode("RES");
        dto.setResourceName("资源");
        dto.setResourceType("PERSON");
        dto.setPoolCode("POOL");
        return dto;
    }
}
