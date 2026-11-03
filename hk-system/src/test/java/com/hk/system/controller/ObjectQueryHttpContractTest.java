package com.hk.system.controller;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hk.common.core.config.JacksonAutoConfiguration;
import com.hk.common.core.excel.importer.domain.ImportLogQuery;
import com.hk.common.core.excel.importer.domain.ImportLogVO;
import com.hk.common.core.excel.importer.service.ImportLogService;
import com.hk.system.api.domain.dto.DeptDTO;
import com.hk.system.service.IDeptService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 对象查询的 HTTP 绑定、分页和树选项契约测试。
 *
 * @author hk
 */
class ObjectQueryHttpContractTest {

    /** HTTP 测试入口。 */
    private MockMvc mvc;

    /** 导入日志查询依赖。 */
    private ImportLogService importLogService;

    /** 部门查询依赖。 */
    private IDeptService deptService;

    /** 创建独立 MVC 环境，使用项目实际日期模块。 */
    @BeforeEach
    void setUp() {
        importLogService = mock(ImportLogService.class);
        deptService = mock(IDeptService.class);
        ImportLogController logs = new ImportLogController();
        DeptController departments = new DeptController();
        ReflectionTestUtils.setField(logs, "importLogService", importLogService);
        ReflectionTestUtils.setField(departments, "deptService", deptService);
        JsonMapper mapper = JsonMapper.builder().defaultTimeZone(TimeZone.getDefault())
                .addModule(new JacksonAutoConfiguration().newDateModule()).build();
        mvc = MockMvcBuilders.standaloneSetup(logs, departments)
                .setMessageConverters(new JacksonJsonHttpMessageConverter(mapper)).build();
    }

    /** 清除模拟查询未经过数据库插件消费的分页上下文。 */
    @AfterEach
    void cleanPage() {
        PageHelper.clearPage();
    }

    /** 验证业务条件绑定到 JSON，分页与排序仍来自 URL。 */
    @Test
    void bindsJsonFiltersWithoutLosingPaginationAndSorting() throws Exception {
        when(importLogService.selectList(any())).thenAnswer(invocation -> {
            Page<?> pagination = PageHelper.getLocalPage();
            assertEquals(3, pagination.getPageNum());
            assertEquals(20, pagination.getPageSize());
            assertEquals("create_time desc", pagination.getOrderBy());
            Page<ImportLogVO> rows = new Page<>(3, 20);
            rows.setTotal(61);
            return rows;
        });
        mvc.perform(post("/importLog/list").param("pageNum", "3").param("pageSize", "20")
                        .param("orderByColumn", "createTime").param("isAsc", "desc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"businessType":"item", "errorCount":0,
                                 "createTimeStart":"2026-11-02 08:30:00", "status":"0"}
                                """))
                .andExpect(status().isOk());
        ArgumentCaptor<ImportLogQuery> query = ArgumentCaptor.forClass(ImportLogQuery.class);
        verify(importLogService).selectList(query.capture());
        assertEquals("item", query.getValue().getBusinessType());
        assertEquals(0, query.getValue().getErrorCount());
        assertEquals("0", query.getValue().getStatus());
        assertEquals("2026-11-02 08:30:00",
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(query.getValue().getCreateTimeStart()));
    }

    /** 验证空筛选可以查询，GET 不再接收对象条件。 */
    @Test
    void acceptsEmptyObjectAndRejectsGet() throws Exception {
        when(importLogService.selectList(any())).thenReturn(List.of());
        mvc.perform(post("/importLog/list").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        mvc.perform(get("/importLog/list").param("businessType", "item"))
                .andExpect(status().isMethodNotAllowed());
    }

    /** 验证树与选项接口也采用 JSON，独立页码继续从 URL 绑定。 */
    @Test
    void bindsTreeFiltersAndSeparateOptionPage() throws Exception {
        when(deptService.selectDeptTreeList(any())).thenReturn(List.of());
        when(deptService.selectDeptList(any())).thenAnswer(invocation -> {
            assertEquals(2, PageHelper.getLocalPage().getPageNum());
            return List.of();
        });
        mvc.perform(post("/dept/treeselect").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deptName\":\"生产\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/dept/options").param("pageNum", "2").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deptName\":\"生产\",\"status\":\"0\"}"))
                .andExpect(status().isOk());
        ArgumentCaptor<DeptDTO> query = ArgumentCaptor.forClass(DeptDTO.class);
        verify(deptService).selectDeptList(query.capture());
        assertEquals("生产", query.getValue().getDeptName());
        assertEquals("0", query.getValue().getStatus());
    }
}
