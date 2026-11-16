package com.hk.basicdata.calendar.mapper;

import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.calendar.domain.HolidayRule;
import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.common.core.mybatis.mapper.BaseSql;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 使用真实映射验证假日规则日期过滤、组织快照和规则编码唯一约束。
 *
 * @author hk
 * @date 2026-11-11 09:43:00
 */
class HolidayRuleMapperTest {

    /**
     * 当前测试独享会话。
     */
    private SqlSession session;

    /**
     * 假日规则映射代理。
     */
    private HolidayRuleMapper mapper;

    /**
     * 创建隔离数据库并加载真实映射。
     *
     * @throws Exception 映射或数据库初始化失败时抛出
     */
    @BeforeEach
    void prepare() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:calendar_" + UUID.randomUUID() + ";MODE=MySQL");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        String resource = "mapper/basicdata/calendar/HolidayRuleMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(HolidayRuleMapper.class);
        try (var statement = session.getConnection().createStatement()) {
            statement.execute("""
CREATE TABLE IF NOT EXISTS `holiday_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
  `rule_code` varchar(20) NOT NULL COMMENT '规则编码',
  `rule_name` varchar(100) NOT NULL COMMENT '规则名称',
  `org_id` bigint NOT NULL COMMENT '组织标识',
  `org_code` varchar(20) NOT NULL COMMENT '组织编码',
  `org_name` varchar(100) DEFAULT NULL COMMENT '组织名称快照',
  `recurrence_type` varchar(20) NOT NULL COMMENT '日期模式：ONCE指定日期、WEEKLY每周、MONTHLY每月',
  `specific_date` date DEFAULT NULL COMMENT '指定日期',
  `week_day` int DEFAULT NULL COMMENT '星期几，1周一至7周日',
  `month_day` int DEFAULT NULL COMMENT '每月几号，不存在该日期时跳过',
  `effective_from` date DEFAULT NULL COMMENT '生效开始日期',
  `effective_to` date DEFAULT NULL COMMENT '生效结束日期',
  `time_ranges` varchar(2000) NOT NULL COMMENT '放假时间段',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_holiday_rule_code` (`rule_code`),
  KEY `idx_holiday_rule_org` (`org_id`),
  CONSTRAINT `chk_holiday_rule_recurrence` CHECK (
    (`recurrence_type`='ONCE' AND `specific_date` IS NOT NULL AND `week_day` IS NULL AND `month_day` IS NULL)
    OR (`recurrence_type`='WEEKLY' AND `specific_date` IS NULL AND `week_day` IS NOT NULL AND `week_day` BETWEEN 1 AND 7 AND `month_day` IS NULL AND `effective_from` IS NOT NULL)
    OR (`recurrence_type`='MONTHLY' AND `specific_date` IS NULL AND `week_day` IS NULL AND `month_day` IS NOT NULL AND `month_day` BETWEEN 1 AND 31 AND `effective_from` IS NOT NULL)),
  CONSTRAINT `chk_holiday_rule_dates` CHECK ((`effective_from` IS NULL OR `effective_to` IS NULL OR `effective_to` >= `effective_from`)
    AND (`specific_date` IS NULL OR ((`effective_from` IS NULL OR `specific_date` >= `effective_from`) AND (`effective_to` IS NULL OR `specific_date` <= `effective_to`)))),
  CONSTRAINT `chk_holiday_rule_ranges` CHECK (CHAR_LENGTH(TRIM(`time_ranges`)) > 0),
  CONSTRAINT `chk_holiday_rule_status` CHECK (`status` IN ('0','1'))
)
""");
        }
    }

    /**
     * 释放隔离会话。
     */
    @AfterEach
    void close() { if (session != null) session.close(); }

    /**
     * 三种模式匹配同一日期，周期边界包含端点，禁用规则被排除。
     */
    @Test
    void matchesRecurrencesAndDateBoundaries() {
        var once = row(1L, ExceptionCalendarRecurrenceType.ONCE);
        once.setSpecificDate(LocalDate.of(2026,11,11));
        var weekly = row(2L, ExceptionCalendarRecurrenceType.WEEKLY);
        weekly.setWeekDay(3);
        var monthly = row(3L, ExceptionCalendarRecurrenceType.MONTHLY);
        monthly.setMonthDay(11);
        var disabled = row(4L, ExceptionCalendarRecurrenceType.MONTHLY);
        disabled.setMonthDay(11);
        disabled.setStatus("1");
        assertEquals(4, mapper.executeBatchInsert(List.of(once, weekly, monthly, disabled)));
        var query = new HolidayRuleDTO();
        query.setOrgId(11L);
        query.setMatchDate(LocalDate.of(2026,11,11));
        assertEquals(3, mapper.selectHolidayRuleList(query).size());
        for (var mode : ExceptionCalendarRecurrenceType.values()) {
            query.setRecurrenceType(mode);
            var matches = mapper.selectHolidayRuleList(query);
            assertEquals(1, matches.size());
            assertSame(mode, matches.get(0).getRecurrenceType());
        }
        query.setRecurrenceType(null);
        query.setMatchDate(LocalDate.of(2026,11,18));
        assertEquals(1, mapper.selectHolidayRuleList(query).size());
        query.setMatchDate(LocalDate.of(2026,12,2));
        assertTrue(mapper.selectHolidayRuleList(query).isEmpty());
        query.setMatchDate(LocalDate.of(2026,11,4));
        assertTrue(mapper.selectHolidayRuleList(query).isEmpty());
        monthly.setMonthDay(31);
        mapper.executeBatchUpdate(List.of(monthly));
        query.setMatchDate(LocalDate.of(2026,11,30));
        assertTrue(mapper.selectHolidayRuleList(query).isEmpty());
    }

    /**
     * 真实批量映射完整保存字段并清除旧模式条件，数据库拒绝重复规则编码。
     */
    @Test
    void updatesModeAndRejectsDuplicateCode() {
        var item = row(1L, ExceptionCalendarRecurrenceType.ONCE);
        item.setSpecificDate(LocalDate.of(2026,11,11));
        mapper.executeBatchInsert(List.of(item));
        item.setRecurrenceType(ExceptionCalendarRecurrenceType.WEEKLY);
        item.setSpecificDate(null);
        item.setWeekDay(3);
        assertEquals(1, mapper.executeBatchUpdate(List.of(item)));
        var query = new HolidayRuleDTO();
        query.setRuleCode("RULE1");
        var actual = mapper.selectHolidayRuleList(query).get(0);
        assertSame(ExceptionCalendarRecurrenceType.WEEKLY, actual.getRecurrenceType());
        assertSame(ExceptionCalendarRecurrenceType.WEEKLY, mapper.selectById(item.getId()).getRecurrenceType());
        assertNull(actual.getSpecificDate());
        assertEquals(3, actual.getWeekDay());
        assertEquals("10:00:00-13:00:00", actual.getTimeRanges());
        item.setId(2L);
        assertThrows(PersistenceException.class, () -> mapper.executeBatchInsert(List.of(item)));
    }

    /**
     * 构建含快照及生效区间的有效规则。
     *
     * @param id 规则主键
     * @param mode 日期模式
     * @return 规则实体
     */
    private HolidayRule row(Long id, ExceptionCalendarRecurrenceType mode) {
        var item = new HolidayRule();
        item.setId(id);
        item.setRuleCode("RULE" + id);
        item.setRuleName("测试规则");
        item.setOrgId(11L);
        item.setOrgCode("R01");
        item.setOrgName("组织一");
        item.setRecurrenceType(mode);
        item.setEffectiveFrom(LocalDate.of(2026,11,11));
        item.setEffectiveTo(LocalDate.of(2026,11,30));
        item.setTimeRanges("10:00:00-13:00:00");
        item.setStatus("0");
        item.setCreateBy("test");
        item.setUpdateBy("test");
        return item;
    }
}
