package com.hk.basicdata.supplier.service.impl;

import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.supplier.convert.SupplierConvert;
import com.hk.basicdata.supplier.domain.Supplier;
import com.hk.basicdata.supplier.domain.dto.SupplierDTO;
import com.hk.basicdata.supplier.domain.vo.SupplierVO;
import com.hk.basicdata.supplier.mapper.SupplierMapper;
import com.hk.common.core.exception.ServiceException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 验证供应商保存的唯一性、字段约束和可空组织关联。
 *
 * @author hk
 * @date 2026-11-13 17:30:00
 */
class SupplierServiceImplTest {

    /**
     * 业务校验工厂。
     */
    private ValidatorFactory factory;

    /**
     * 供应商数据库访问替身。
     */
    private SupplierMapper mapper;

    /**
     * 组织数据库访问替身。
     */
    private OrganizationMapper organizations;

    /**
     * 保留真实校验流程的业务服务。
     */
    private SupplierServiceImpl service;

    /**
     * 初始化真实转换器和字段校验器。
     */
    @BeforeEach
    void prepare() {
        factory = Validation.buildDefaultValidatorFactory();
        mapper = mock(SupplierMapper.class);
        organizations = mock(OrganizationMapper.class);
        service = spy(new SupplierServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "supplierConvert", Mappers.getMapper(SupplierConvert.class));
        ReflectionTestUtils.setField(service, "organizationMapper", organizations);
        ReflectionTestUtils.setField(service, "validator", factory.getValidator());
        doReturn(true).when(service).save(any(Supplier.class));
    }

    /**
     * 释放校验工厂。
     */
    @AfterEach
    void close() {
        factory.close();
    }

    /**
     * 新增忽略客户端主键和虚假组织快照，缺省状态使用公共默认值。
     */
    @Test
    void resolvesOrganizationSnapshotAndIgnoresClientId() {
        var org = new Organization();
        org.setId(11L);
        org.setOrgCode("ORG01");
        org.setOrgName("真实组织");
        when(organizations.selectOne(any())).thenReturn(org);
        var dto = request();
        dto.setId(99L);
        dto.setOrgCode("org01");
        dto.setOrgId(999L);
        dto.setOrgName("虚假组织");
        assertTrue(service.insertSupplier(dto));
        verify(mapper).selectBySupplierCodeAndOrgCode(argThat(query -> "S01".equals(query.getSupplierCode())
                && "ORG01".equals(query.getOrgCode())));
        verify(service).save(argThat(item -> item.getId() == null && item.getOrgId().equals(11L)
                && "真实组织".equals(item.getOrgName()) && "0".equals(item.getStatus())));
    }

    /**
     * 修改允许保留自身编码，并能清空已有组织关联和保留创建审计字段。
     */
    @Test
    void clearsOptionalOrganizationOnUpdate() {
        var original = new Supplier();
        original.setId(22L);
        original.setStatus("1");
        original.setCreateBy("creator");
        original.setCreateTime(new Date(1000));
        doReturn(original).when(service).getById(22L);
        var duplicate = new SupplierVO();
        duplicate.setId(22L);
        when(mapper.selectBySupplierCodeAndOrgCode(any())).thenReturn(duplicate);
        when(mapper.batchUpdate(anyList())).thenReturn(1);
        var dto = request();
        dto.setId(22L);
        dto.setOrgId(99L);
        dto.setOrgName("旧组织");
        assertTrue(service.updateSupplier(dto));
        verify(mapper).batchUpdate(argThat(rows -> rows.size() == 1 && rows.stream().allMatch(item ->
                item.getOrgId() == null && item.getOrgName() == null && item.getOrgCode() == null
                        && "1".equals(item.getStatus())
                        && original.getCreateTime().equals(item.getCreateTime()))));
        verifyNoInteractions(organizations);
    }

    /**
     * 新增和修改均拒绝同一组织内其他记录占用的编码以及不存在的组织。
     */
    @Test
    void rejectsDuplicateCodeAndMissingOrganizationBeforeWrite() {
        var dto = request();
        var duplicate = new SupplierVO();
        duplicate.setId(33L);
        when(mapper.selectBySupplierCodeAndOrgCode(any())).thenReturn(duplicate);
        assertThrows(ServiceException.class, () -> service.insertSupplier(dto));
        var original = new Supplier();
        original.setId(22L);
        original.setStatus("0");
        doReturn(original).when(service).getById(22L);
        dto.setId(22L);
        assertThrows(ServiceException.class, () -> service.updateSupplier(dto));
        when(mapper.selectBySupplierCodeAndOrgCode(any())).thenReturn(null);
        dto.setOrgCode("MISSING");
        assertThrows(ServiceException.class, () -> service.insertSupplier(dto));
        verify(service, never()).save(any(Supplier.class));
        verify(mapper, never()).batchUpdate(anyList());
    }

    /**
     * 新增和修改使用目标组织参与唯一校验，允许跨组织同编码，拒绝修改为已有组合。
     */
    @Test
    void validatesTargetOrganizationForInsertAndUpdate() {
        var org = new Organization();
        org.setId(11L);
        org.setOrgCode("ORG02");
        org.setOrgName("组织二");
        when(organizations.selectOne(any())).thenReturn(org);
        var duplicate = new SupplierVO();
        duplicate.setId(33L);
        when(mapper.selectBySupplierCodeAndOrgCode(any())).thenAnswer(invocation -> {
            SupplierDTO query = invocation.getArgument(0);
            return "ORG01".equals(query.getOrgCode()) ? duplicate : null;
        });
        var dto = request();
        dto.setOrgCode("ORG02");
        assertTrue(service.insertSupplier(dto));
        var original = new Supplier();
        original.setId(22L);
        original.setStatus("0");
        doReturn(original).when(service).getById(22L);
        dto.setId(22L);
        when(mapper.batchUpdate(anyList())).thenReturn(1);
        assertTrue(service.updateSupplier(dto));
        org.setOrgCode("ORG01");
        dto.setOrgCode("ORG01");
        assertThrows(ServiceException.class, () -> service.insertSupplier(dto));
        assertThrows(ServiceException.class, () -> service.updateSupplier(dto));
        verify(mapper, times(1)).batchUpdate(anyList());
    }

    /**
     * 编码名称必填、长度上限、类别及状态枚举在写库前执行。
     */
    @Test
    void validatesRequiredFieldsLengthsAndEnums() {
        for (String field : List.of("supplierCode", "supplierName", "supplierGrade", "supplierType", "status")) {
            var dto = request();
            String value = switch (field) {
                case "supplierCode" -> " ";
                case "supplierName" -> "名".repeat(51);
                case "supplierGrade" -> "A".repeat(11);
                default -> "INVALID";
            };
            ReflectionTestUtils.setField(dto, field, value);
            assertThrows(ServiceException.class, () -> service.insertSupplier(dto), field);
        }
        verify(service, never()).save(any(Supplier.class));
    }

    /**
     * 构造仅包含必填业务字段的请求。
     *
     * @return 有效供应商请求
     */
    private SupplierDTO request() {
        var dto = new SupplierDTO();
        dto.setSupplierCode("S01");
        dto.setSupplierName("测试供应商");
        return dto;
    }
}
