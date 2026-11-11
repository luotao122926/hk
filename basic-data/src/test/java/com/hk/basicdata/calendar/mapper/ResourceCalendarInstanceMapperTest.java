package com.hk.basicdata.calendar.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.calendar.domain.ResourceCalendarInstance;
import com.hk.basicdata.calendar.domain.ShiftRule;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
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
 * 使用真实映射验证日历实例日期过滤、对象关联、时间戳和业务唯一约束。
 *
 * @author hk
 * @date 2026-11-11 09:43:00
 */
class ResourceCalendarInstanceMapperTest {

    /**
     * 当前测试独享会话。
     */
    private SqlSession session;

    private ResourceCalendarInstanceMapper mapper;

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
        String resource = "mapper/basicdata/calendar/ResourceCalendarInstanceMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        String shiftResource = "mapper/basicdata/calendar/ShiftRuleMapper.xml";
        try (var input = Resources.getResourceAsStream(shiftResource)) {
            new XMLMapperBuilder(input, configuration, shiftResource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(ResourceCalendarInstanceMapper.class);
        try (var statement = session.getConnection().createStatement()) {
            statement.execute("create table shift_rule(id bigint primary key, shift_code varchar(20) not null unique, shift_name varchar(100) not null, start_date date, end_date date, shift_hours_per_day decimal(9,4), status char(1), create_by varchar(64), create_time timestamp, update_by varchar(64), update_time timestamp, remark varchar(500))");
            statement.execute("insert into shift_rule(id,shift_code,shift_name,start_date,end_date,shift_hours_per_day) values(11,'DAY','白班',null,null,8)");
            statement.execute("create table resource_calendar_instance(id bigint primary key,object_type varchar(20),object_id bigint,object_code varchar(20),object_name varchar(100),cal_date date,effective_available_hours decimal(12,6),generated_at varchar(2000),status char(1),create_by varchar(64),create_time timestamp,update_by varchar(64),update_time timestamp,remark varchar(500), unique(object_type,object_code,cal_date))");
        }
    }

    /**
     * 释放隔离会话。
     */
    @AfterEach
    void close() { if (session != null) session.close(); }

    /**
     * 同一编码在不同类型可共存，组合唯一键拒绝重复，日期和时间范围交集生效。
     */
    @Test
    void persistsSnapshotsAndFiltersRanges() {
        var row = new ResourceCalendarInstance();
        row.setId(1L);
        row.setObjectType("RESOURCE_POOL");
        row.setObjectId(11L);
        row.setObjectCode("R01");
        row.setObjectName("资源池一");
        row.setCalDate(LocalDate.of(2026,11,11));
        row.setEffectiveAvailableHours(new BigDecimal("0.033333"));
        row.setGeneratedAt("10:00:00-13:00:00");
        assertEquals(1, mapper.executeBatchInsert(List.of(row)));
        var query = new ResourceCalendarInstanceDTO();
        query.setObjectType("RESOURCE_POOL");
        query.setObjectCode("R01");
        query.setCalDateStart(row.getCalDate());
        query.setGeneratedAt(row.getGeneratedAt());
        var actual = mapper.selectResourceCalendarInstanceList(query).get(0);
        assertEquals("资源池一", actual.getObjectName());
        assertEquals(row.getGeneratedAt(), actual.getGeneratedAt());
        assertEquals(0, row.getEffectiveAvailableHours().compareTo(actual.getEffectiveAvailableHours()));
        row.setObjectName("快照更新");
        assertEquals(1, mapper.executeBatchUpdate(List.of(row)));
        assertEquals("快照更新", mapper.selectResourceCalendarInstanceList(query).get(0).getObjectName());
        row.setId(2L);
        assertThrows(PersistenceException.class, () -> mapper.executeBatchInsert(List.of(row)));
        row.setObjectType("RESOURCE");
        assertEquals(1, mapper.executeBatchInsert(List.of(row)));
        query.setGeneratedAt("14:00:00-15:00:00");
        assertTrue(mapper.selectResourceCalendarInstanceList(query).isEmpty());
    }
}
