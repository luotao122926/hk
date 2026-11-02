package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.domain.ShiftRule;
import com.hk.basicdata.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.domain.HolidayRule;
import com.hk.basicdata.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.domain.ExceptionCalendar;
import com.hk.basicdata.domain.dto.ExceptionCalendarDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 日历规则映射、默认主键及仅主键唯一的持久化测试。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
class CalendarRuleMapperTest {

    /**
     * 验证班次规则允许业务内容重复、自动生成不同主键，且批量更新和字段过滤正确。
     *
     * @throws Exception 数据库或映射执行失败时抛出
     */
    @Test
    void persistsShiftRuleWithDefaultId() throws Exception {
        try (var session = openSession("ShiftRule")) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS `shift_rule` (
                            `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
                            `pool_id` bigint NOT NULL COMMENT '资源池标识',
                            `pool_code` varchar(20) NOT NULL COMMENT '资源池编码',
                            `pool_name` varchar(100) DEFAULT NULL COMMENT '资源池名称',
                            `start_date` date DEFAULT NULL COMMENT '起始日期',
                            `end_date` date DEFAULT NULL COMMENT '截止日期',
                            `shift_hours_per_day` decimal(9,4) NOT NULL COMMENT '每天班次时长（小时）',
                            `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态（0启用 1停用）',
                            `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
                            `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                            `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
                            `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                            `remark` varchar(500) DEFAULT '' COMMENT '备注',
                            PRIMARY KEY (`id`),
                            KEY `idx_shift_rule_pool` (`pool_id`),
                            CONSTRAINT `chk_shift_rule_status` CHECK (`status` IN ('0', '1')),
                            CONSTRAINT `chk_shift_rule_dates` CHECK (`start_date` IS NULL OR `end_date` IS NULL OR `end_date` >= `start_date`),
                            CONSTRAINT `chk_shift_rule_hours` CHECK (`shift_hours_per_day` > 0)
                        );
                        """);
            }
            var mapper = session.getMapper(ShiftRuleMapper.class);
            ShiftRule first = new ShiftRule();
            ShiftRule second = new ShiftRule();
            for (ShiftRule row : List.of(first, second)) {
                row.setPoolId(10L);
                row.setPoolCode("REF");
                row.setPoolName("关联名称");
                row.setStatus("0");
                row.setStartDate(LocalDate.of(2026, 10, 30));
                row.setEndDate(LocalDate.of(2026, 11, 1));
                row.setShiftHoursPerDay(new BigDecimal("8.1234"));
            }
            assertEquals(2, mapper.batchInsert(List.of(first, second)));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            assertEquals(2, mapper.selectShiftRuleList(new ShiftRuleDTO()).size());
            first.setStartDate(null);
            first.setEndDate(null);
            first.setShiftHoursPerDay(new BigDecimal("6.1234"));
            first.setRemark("更新备注");
            assertEquals(1, mapper.batchUpdate(List.of(first)));
            ShiftRuleDTO query = new ShiftRuleDTO();
            query.setId(first.getId());
            query.setPoolCode("REF");
            query.setRemark("更新");
            var rows = mapper.selectShiftRuleList(query);
            assertEquals(1, rows.size());
            assertEquals("关联名称", rows.get(0).getPoolName());
            assertNotNull(rows.get(0).getCreateTime());
            assertNotNull(rows.get(0).getUpdateTime());
            assertNull(rows.get(0).getStartDate());
            assertNull(rows.get(0).getEndDate());
            assertEquals(new BigDecimal("6.1234"), rows.get(0).getShiftHoursPerDay());
            query.setPoolCode("MISSING");
            assertTrue(mapper.selectShiftRuleList(query).isEmpty());
        }
    }

    /**
     * 验证假日规则允许业务内容重复、自动生成不同主键，且批量更新和字段过滤正确。
     *
     * @throws Exception 数据库或映射执行失败时抛出
     */
    @Test
    void persistsHolidayRuleWithDefaultId() throws Exception {
        try (var session = openSession("HolidayRule")) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS `holiday_rule` (
                            `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
                            `org_id` bigint NOT NULL COMMENT '组织标识',
                            `org_code` varchar(20) NOT NULL COMMENT '组织编码',
                            `org_name` varchar(100) DEFAULT NULL COMMENT '组织名称',
                            `holiday_rule` varchar(100) DEFAULT NULL COMMENT '规则',
                            `is_holiday_flag` varchar(2) NOT NULL COMMENT '是否假日',
                            `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态（0启用 1停用）',
                            `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
                            `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                            `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
                            `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                            `remark` varchar(500) DEFAULT '' COMMENT '备注',
                            PRIMARY KEY (`id`),
                            KEY `idx_holiday_rule_org` (`org_id`),
                            CONSTRAINT `chk_holiday_rule_status` CHECK (`status` IN ('0', '1')),
                            CONSTRAINT `chk_holiday_rule_flag` CHECK (`is_holiday_flag` IN ('Y', 'N'))
                        );
                        """);
            }
            var mapper = session.getMapper(HolidayRuleMapper.class);
            HolidayRule first = new HolidayRule();
            HolidayRule second = new HolidayRule();
            for (HolidayRule row : List.of(first, second)) {
                row.setOrgId(10L);
                row.setOrgCode("REF");
                row.setOrgName("关联名称");
                row.setStatus("0");
                row.setHolidayRule("每周日");
                row.setIsHolidayFlag("Y");
            }
            assertEquals(2, mapper.batchInsert(List.of(first, second)));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            assertEquals(2, mapper.selectHolidayRuleList(new HolidayRuleDTO()).size());
            first.setIsHolidayFlag("N");
            first.setRemark("更新备注");
            assertEquals(1, mapper.batchUpdate(List.of(first)));
            HolidayRuleDTO query = new HolidayRuleDTO();
            query.setId(first.getId());
            query.setOrgCode("REF");
            query.setRemark("更新");
            var rows = mapper.selectHolidayRuleList(query);
            assertEquals(1, rows.size());
            assertEquals("关联名称", rows.get(0).getOrgName());
            assertNotNull(rows.get(0).getCreateTime());
            assertNotNull(rows.get(0).getUpdateTime());
            assertEquals("N", rows.get(0).getIsHolidayFlag());
            query.setOrgCode("MISSING");
            assertTrue(mapper.selectHolidayRuleList(query).isEmpty());
        }
    }

    /**
     * 验证异常日历允许业务内容重复、自动生成不同主键，且批量更新和字段过滤正确。
     *
     * @throws Exception 数据库或映射执行失败时抛出
     */
    @Test
    void persistsExceptionCalendarWithDefaultId() throws Exception {
        try (var session = openSession("ExceptionCalendar")) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS `exception_calendar` (
                            `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
                            `resource_id` bigint NOT NULL COMMENT '资源标识',
                            `resource_code` varchar(20) NOT NULL COMMENT '资源编码',
                            `resource_name` varchar(100) DEFAULT NULL COMMENT '资源名称',
                            `rule` varchar(100) DEFAULT NULL COMMENT '规则',
                            `maintenance_hours` decimal(9,4) NOT NULL COMMENT '维护保养时长（小时）',
                            `source_type` varchar(20) NOT NULL COMMENT '来源',
                            `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态（0启用 1停用）',
                            `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
                            `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                            `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
                            `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                            `remark` varchar(500) DEFAULT '' COMMENT '备注',
                            PRIMARY KEY (`id`),
                            KEY `idx_exception_calendar_resource` (`resource_id`),
                            CONSTRAINT `chk_exception_calendar_status` CHECK (`status` IN ('0', '1')),
                            CONSTRAINT `chk_exception_calendar_hours` CHECK (`maintenance_hours` >= 0),
                            CONSTRAINT `chk_exception_calendar_source` CHECK (`source_type` IN ('ENTERPRISE_IMPORT', 'STANDARD_MAINTENANCE'))
                        );
                        """);
            }
            var mapper = session.getMapper(ExceptionCalendarMapper.class);
            ExceptionCalendar first = new ExceptionCalendar();
            ExceptionCalendar second = new ExceptionCalendar();
            for (ExceptionCalendar row : List.of(first, second)) {
                row.setResourceId(10L);
                row.setResourceCode("REF");
                row.setResourceName("关联名称");
                row.setStatus("0");
                row.setRule("每月一日");
                row.setMaintenanceHours(new BigDecimal("0.5000"));
                row.setSourceType("STANDARD_MAINTENANCE");
            }
            assertEquals(2, mapper.batchInsert(List.of(first, second)));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            assertEquals(2, mapper.selectExceptionCalendarList(new ExceptionCalendarDTO()).size());
            first.setMaintenanceHours(BigDecimal.ZERO);
            first.setRemark("更新备注");
            assertEquals(1, mapper.batchUpdate(List.of(first)));
            ExceptionCalendarDTO query = new ExceptionCalendarDTO();
            query.setId(first.getId());
            query.setResourceCode("REF");
            query.setRemark("更新");
            var rows = mapper.selectExceptionCalendarList(query);
            assertEquals(1, rows.size());
            assertEquals("关联名称", rows.get(0).getResourceName());
            assertNotNull(rows.get(0).getCreateTime());
            assertNotNull(rows.get(0).getUpdateTime());
            assertEquals(new BigDecimal("0.0000"), rows.get(0).getMaintenanceHours());
            assertEquals("STANDARD_MAINTENANCE", rows.get(0).getSourceType());
            query.setResourceCode("MISSING");
            assertTrue(mapper.selectExceptionCalendarList(query).isEmpty());
        }
    }

    /**
     * 为单个映射建立独立的内存数据库会话。
     *
     * @param model 模型名称
     * @return 映射会话
     * @throws Exception 映射文件解析失败时抛出
     */
    private SqlSession openSession(String model) throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("calendars", new JdbcTransactionFactory(), dataSource));
        String resource = "mapper/basicdata/" + model + "Mapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        return new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
    }
}
