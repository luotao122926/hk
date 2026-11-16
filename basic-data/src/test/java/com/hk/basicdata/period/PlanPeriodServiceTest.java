package com.hk.basicdata.period;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.mybatis.mapper.BaseSql;
import com.hk.basicdata.period.convert.PlanPeriodConvert;
import com.hk.basicdata.period.domain.PlanPeriod;
import com.hk.basicdata.period.domain.dto.PlanPeriodDTO;
import com.hk.basicdata.period.mapper.PlanPeriodMapper;
import com.hk.basicdata.period.service.impl.PlanPeriodServiceImpl;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 使用真实建表定义、映射和转换器验证计划周期计算、持久化及并发保护。
 *
 * @author hk
 * @date 2026-11-16 10:00:00
 */
class PlanPeriodServiceTest {

    /**
     * 隔离的数据库会话。
     */
    private SqlSession session;

    /**
     * 真实的周期数据库映射代理。
     */
    private PlanPeriodMapper mapper;

    /**
     * 待验证的业务服务。
     */
    private PlanPeriodServiceImpl service;

    /**
     * 参数校验工厂。
     */
    private ValidatorFactory factory;

    /**
     * 初始化隔离数据库及真实的业务依赖。
     *
     * @throws Exception 建表或映射加载失败时抛出
     */
    @BeforeEach
    void prepare() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:period_" + UUID.randomUUID() + ";MODE=MySQL");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        String resource = "mapper/basicdata/period/PlanPeriodMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(PlanPeriodMapper.class);
        Path root = Path.of("").toAbsolutePath();
        if (!Files.isDirectory(root.resolve("sql"))) {
            root = root.getParent();
        }
        String ddl = Files.readString(root.resolve("sql/mysql/hk-basic/01_基础主数据/DDL.sql"));
        var definition = Pattern.compile("CREATE TABLE IF NOT EXISTS `plan_period`.*?;", Pattern.DOTALL).matcher(ddl);
        assertTrue(definition.find());
        try (var sql = session.getConnection().createStatement()) {
            sql.execute(definition.group());
        }
        factory = Validation.buildDefaultValidatorFactory();
        service = new PlanPeriodServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "convert", Mappers.getMapper(PlanPeriodConvert.class));
        ReflectionTestUtils.setField(service, "validator", factory.getValidator());
    }

    /**
     * 关闭隔离会话和校验工厂。
     */
    @AfterEach
    void close() {
        if (session != null) session.close();
        if (factory != null) factory.close();
    }

    /**
     * 月度冻结后再展望，日期包含两端且预览不创建记录。
     */
    @Test
    void calculatesIndependentDurationsWithoutPersistingPreview() {
        PlanPeriodDTO dto = config("2027-01-01", 1, "MONTH", 2, "MONTH");
        var result = service.previewPeriod(dto);
        assertEquals(LocalDate.of(2027, 1, 31), result.getFrozenEndDate());
        assertEquals(LocalDate.of(2027, 2, 1), result.getOutlookStartDate());
        assertEquals(LocalDate.of(2027, 3, 31), result.getEndDate());
        assertEquals(31L, result.getFrozenDays());
        assertEquals(59L, result.getOutlookDays());
        assertEquals(90L, result.getTotalDays());
        assertNull(service.getCurrentPeriod());
    }

    /**
     * 周为连续七天，零冻结时全部日期属于展望区。
     */
    @Test
    void calculatesContinuousWeeksAndZeroFrozenPeriod() {
        var weekly = service.previewPeriod(config("2026-11-16", 2, "WEEK", 3, "MONTH"));
        assertEquals(LocalDate.of(2026, 11, 29), weekly.getFrozenEndDate());
        assertEquals(LocalDate.of(2027, 2, 27), weekly.getEndDate());
        var zero = service.previewPeriod(config("2027-01-01", 0, "DAY", 1, "WEEK"));
        assertNull(zero.getFrozenStartDate());
        assertNull(zero.getFrozenEndDate());
        assertEquals(LocalDate.of(2027, 1, 1), zero.getOutlookStartDate());
        assertEquals(LocalDate.of(2027, 1, 7), zero.getEndDate());
        assertEquals(0L, zero.getFrozenDays());
    }

    /**
     * 月末及闰年分别顺延，不能合并为一次月份加法。
     */
    @Test
    void handlesMonthEndsLeapDaysAndSequentialAddition() {
        var monthEnd = service.previewPeriod(config("2027-01-31", 1, "MONTH", 1, "MONTH"));
        assertEquals(LocalDate.of(2027, 2, 28), monthEnd.getOutlookStartDate());
        assertEquals(LocalDate.of(2027, 3, 27), monthEnd.getEndDate());
        var leap = service.previewPeriod(config("2028-02-29", 1, "YEAR", 1, "DAY"));
        assertEquals(LocalDate.of(2029, 2, 28), leap.getOutlookStartDate());
        assertEquals(LocalDate.of(2029, 2, 28), leap.getEndDate());
    }

    /**
     * 拒绝不合法的时长、枚举和超出数据库范围的日期。
     */
    @Test
    void rejectsInvalidConfigurationBeforeDatabaseWrites() {
        assertThrows(ServiceException.class, () -> service.previewPeriod(config("2027-01-01", -1, "DAY", 1, "MONTH")));
        assertThrows(ServiceException.class, () -> service.previewPeriod(config("2027-01-01", 0, "DAY", 0, "MONTH")));
        assertThrows(ServiceException.class, () -> service.previewPeriod(config("2027-01-01", 1, "INVALID", 1, "MONTH")));
        assertThrows(ServiceException.class, () -> service.previewPeriod(config("0999-12-31", 0, "DAY", 1, "DAY")));
        assertThrows(ServiceException.class, () -> service.previewPeriod(config("9999-12-31", 0, "DAY", 1, "YEAR")));
        assertThrows(ServiceException.class, () -> service.previewPeriod(config("2027-01-01", 1, "DAY", Integer.MAX_VALUE, "YEAR")));
        assertNull(service.getCurrentPeriod());
    }

    /**
     * 首次保存生成雪花主键和公共启用状态，修改保留主键，旧表单和过时的首次保存被拒绝。
     */
    @Test
    void persistsSingletonAndRejectsStaleWrites() {
        PlanPeriodDTO dto = config("2027-01-01", 1, "MONTH", 2, "MONTH");
        var first = service.savePeriod(dto);
        PlanPeriod stored = mapper.selectOne(null);
        Long generatedId = stored.getId();
        assertTrue(generatedId > 1L);
        assertEquals(CommonStatus.ENABLED.getCode(), stored.getStatus());
        assertNotNull(first.getUpdateTime());
        assertThrows(ServiceException.class, () -> service.savePeriod(dto));
        dto.setExpectedUpdateTime(first.getUpdateTime());
        dto.setOutlookDuration(3);
        var second = service.savePeriod(dto);
        assertEquals(LocalDate.of(2027, 4, 30), second.getEndDate());
        assertNotEquals(first.getUpdateTime(), second.getUpdateTime());
        assertThrows(ServiceException.class, () -> service.savePeriod(dto));
        assertEquals(1L, mapper.selectCount(null));
        assertEquals(generatedId, mapper.selectOne(null).getId());
        assertEquals(LocalDate.of(2027, 4, 30), service.getCurrentPeriod().getEndDate());
    }

    /**
     * 数据库阻止额外单例及不合法的单位或时长。
     */
    @Test
    void enforcesDatabaseConstraints() {
        PlanPeriod entity = Mappers.getMapper(PlanPeriodConvert.class).toEntity(config("2027-01-01", 0, "DAY", 1, "MONTH"));
        entity.setId(2L);
        entity.setSingletonKey(2);
        entity.setStatus(CommonStatus.ENABLED.getCode());
        entity.setUpdateTime(new Date());
        assertThrows(PersistenceException.class, () -> mapper.insert(entity));
        entity.setId(1L);
        entity.setSingletonKey(1);
        entity.setFrozenDuration(-1);
        assertThrows(PersistenceException.class, () -> mapper.insert(entity));
        entity.setFrozenDuration(0);
        entity.setOutlookUnit("INVALID");
        assertThrows(PersistenceException.class, () -> mapper.insert(entity));
    }

    /**
     * 构造用于不同日期边界场景的配置。
     *
     * @param start 周期起点
     * @param frozen 冻结时长
     * @param frozenUnit 冻结单位
     * @param outlook 展望时长
     * @param outlookUnit 展望单位
     * @return 配置参数
     */
    private PlanPeriodDTO config(String start, int frozen, String frozenUnit, int outlook, String outlookUnit) {
        PlanPeriodDTO dto = new PlanPeriodDTO();
        dto.setStartDate(LocalDate.parse(start));
        dto.setFrozenDuration(frozen);
        dto.setFrozenUnit(frozenUnit);
        dto.setOutlookDuration(outlook);
        dto.setOutlookUnit(outlookUnit);
        return dto;
    }
}
