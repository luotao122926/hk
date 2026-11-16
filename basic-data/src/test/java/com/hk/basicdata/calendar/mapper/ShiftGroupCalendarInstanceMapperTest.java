package com.hk.basicdata.calendar.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.calendar.domain.ShiftGroupCalendarInstance;
import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.dto.ShiftGroupCalendarInstanceDTO;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 使用真实映射验证日历实例日期过滤、规则关联、可用时间文本和业务唯一约束。
 *
 * @author hk
 * @date 2026-11-11 09:43:00
 */
class ShiftGroupCalendarInstanceMapperTest {

    /**
     * 当前测试独享会话。
     */
    private SqlSession session;

    private ShiftGroupCalendarInstanceMapper mapper;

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
        String resource = "mapper/basicdata/calendar/ShiftGroupCalendarInstanceMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        String shiftResource = "mapper/basicdata/calendar/ShiftRuleMapper.xml";
        try (var input = Resources.getResourceAsStream(shiftResource)) {
            new XMLMapperBuilder(input, configuration, shiftResource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(ShiftGroupCalendarInstanceMapper.class);
        try (var statement = session.getConnection().createStatement()) {
            statement.execute("create table shift_rule(id bigint primary key, shift_code varchar(20) not null unique, shift_name varchar(100) not null, start_date date, end_date date, shift_hours_per_day decimal(9,4), status char(1), create_by varchar(64), create_time timestamp, update_by varchar(64), update_time timestamp, remark varchar(500))");
            statement.execute("insert into shift_rule(id,shift_code,shift_name,start_date,end_date,shift_hours_per_day) values(11,'DAY','白班',null,null,8)");
            statement.execute("create table shift_group_calendar_instance(id bigint primary key, cal_date date not null, "
                    + "effective_available_hours decimal(12,6) not null check(effective_available_hours >= 0), "
                    + "shift_rule_id bigint not null references shift_rule(id), shift_rule_code varchar(20), shift_rule_name varchar(100), "
                    + "generated_at varchar(2000), status char(1), create_by varchar(64), create_time timestamp, "
                    + "update_by varchar(64), update_time timestamp, remark varchar(500), unique(cal_date, shift_rule_id))");
        }
    }

    /**
     * 释放测试数据库会话。
     */
    @AfterEach
    void close() {
        if (session != null) session.close();
    }

    /**
     * 日期范围与集合主键条件在数据库中交集过滤，字符串原样返回。
     */
    @Test
    void filtersIdsAndDateBoundariesAndPreservesAvailabilityText() {
        var first = row(1L, "2026-11-10");
        var second = row(2L, "2026-11-11");
        mapper.executeBatchInsert(List.of(first, second));
        var query = new ShiftGroupCalendarInstanceDTO();
        query.setIds(List.of(1L, 2L));
        query.setCalDateStart(LocalDate.parse("2026-11-11"));
        query.setCalDateEnd(LocalDate.parse("2026-11-11"));
        var rows = mapper.selectShiftGroupCalendarInstanceList(query);
        assertEquals(1, rows.size());
        assertEquals(2L, rows.get(0).getId());
        assertEquals(second.getGeneratedAt(), rows.get(0).getGeneratedAt());
        assertEquals("DAY", rows.get(0).getShiftRuleCode());
        assertEquals("白班", rows.get(0).getShiftRuleName());
        query.setIds(List.of(1L));
        assertTrue(mapper.selectShiftGroupCalendarInstanceList(query).isEmpty());
    }

    /**
     * 批量更新保持零小时和字符串可用时间。
     */
    @Test
    void updatesAvailabilityText() {
        var item = row(1L, "2026-11-11");
        mapper.executeBatchInsert(List.of(item));
        item.setEffectiveAvailableHours(BigDecimal.ZERO);
        item.setGeneratedAt("08:00-12:00;13:00-17:00");
        assertEquals(1, mapper.executeBatchUpdate(List.of(item)));
        var result = mapper.selectShiftGroupCalendarInstanceList(new ShiftGroupCalendarInstanceDTO()).get(0);
        assertEquals(0, result.getEffectiveAvailableHours().compareTo(BigDecimal.ZERO));
        assertEquals(item.getGeneratedAt(), result.getGeneratedAt());
    }

    /**
     * 构造拥有有效班次关联的测试数据。
     *
     * @param id 主键
     * @param date 日期
     * @return 测试实例
     */
    private ShiftGroupCalendarInstance row(Long id, String date) {
        var item = new ShiftGroupCalendarInstance();
        item.setId(id);
        item.setCalDate(LocalDate.parse(date));
        item.setEffectiveAvailableHours(BigDecimal.valueOf(8));
        item.setShiftRuleId(11L);
        item.setShiftRuleCode("DAY");
        item.setShiftRuleName("白班");
        item.setGeneratedAt("08:00-12:00 / 13:00-17:00");
        item.setStatus("0");
        return item;
    }
    /**
     * 相同日期与班次规则重复写入被数据库拒绝。
     */
    @Test
    void rejectsDuplicateDateAndShift() {
        mapper.executeBatchInsert(List.of(row(1L, "2026-11-11")));
        var query = new ShiftGroupCalendarInstanceDTO();
        query.setCalDate(LocalDate.parse("2026-11-11"));
        query.setShiftRuleId(11L);
        assertEquals(1L, mapper.selectByCalendarKey(query).getId());
        assertThrows(PersistenceException.class,
                () -> mapper.executeBatchInsert(List.of(row(2L, "2026-11-11"))));
    }
    /**
     * 班次规则真实映射无需资源池字段即可新增、按日期查询和修改时长。
     */
    @Test
    void persistsShiftRuleWithoutResourcePool() {
        var shiftMapper = session.getMapper(ShiftRuleMapper.class);
        var rule = new ShiftRule();
        rule.setId(12L);
        rule.setShiftCode("NIGHT");
        rule.setShiftName("夜班");
        rule.setStartDate(LocalDate.of(2026, 11, 1));
        rule.setEndDate(LocalDate.of(2026, 11, 30));
        rule.setShiftHoursPerDay(new BigDecimal("8.0000"));
        rule.setStatus("0");
        assertEquals(1, shiftMapper.executeBatchInsert(List.of(rule)));
        var query = new ShiftRuleDTO();
        query.setId(12L);
        query.setShiftCode("NIGHT");
        query.setShiftName("夜");
        query.setStartDateStart(LocalDate.of(2026, 11, 1));
        query.setStartDateEnd(LocalDate.of(2026, 11, 1));
        assertEquals(1, shiftMapper.selectShiftRuleList(query).size());
        rule.setShiftHoursPerDay(new BigDecimal("7.5000"));
        assertEquals(1, shiftMapper.executeBatchUpdate(List.of(rule)));
        assertEquals(0, shiftMapper.selectShiftRuleList(query).get(0).getShiftHoursPerDay()
                .compareTo(new BigDecimal("7.5000")));
    }
    /**
     * 班次编码单独唯一，编码查询不会被记录主键条件影响。
     */
    @Test
    void rejectsDuplicateShiftCode() {
        var shiftMapper = session.getMapper(ShiftRuleMapper.class);
        var query = new ShiftRuleDTO();
        query.setShiftCode("DAY");
        query.setId(99L);
        assertEquals(11L, shiftMapper.selectByShiftCode(query).getId());
        var rule = new ShiftRule();
        rule.setId(12L);
        rule.setShiftCode("DAY");
        rule.setShiftName("重名编码");
        rule.setShiftHoursPerDay(BigDecimal.ONE);
        assertThrows(PersistenceException.class, () -> shiftMapper.executeBatchInsert(List.of(rule)));
    }
}
