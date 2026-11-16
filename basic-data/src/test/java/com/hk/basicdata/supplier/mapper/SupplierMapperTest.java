package com.hk.basicdata.supplier.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.supplier.domain.Supplier;
import com.hk.basicdata.supplier.domain.dto.SupplierDTO;
import com.hk.common.core.mybatis.mapper.BaseSql;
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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 使用仓库建表定义及真实映射验证供应商持久化和数据库约束。
 *
 * @author hk
 * @date 2026-11-13 17:30:00
 */
class SupplierMapperTest {

    /**
     * 隔离数据库会话。
     */
    private SqlSession session;

    /**
     * 当前会话的供应商映射代理。
     */
    private SupplierMapper mapper;

    /**
     * 加载真实映射及仓库中的供应商建表语句。
     *
     * @throws Exception 数据库或映射初始化失败时抛出
     */
    @BeforeEach
    void prepare() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:supplier_" + UUID.randomUUID() + ";MODE=MySQL");
        var configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        String resource = "mapper/basicdata/supplier/SupplierMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(SupplierMapper.class);
        Path root = Path.of("").toAbsolutePath();
        if (!Files.isDirectory(root.resolve("sql"))) {
            root = root.getParent();
        }
        String ddl = Files.readString(root.resolve("sql/mysql/hk-basic/01_基础主数据/DDL.sql"));
        var statement = Pattern.compile("CREATE TABLE IF NOT EXISTS `supplier`.*?;", Pattern.DOTALL).matcher(ddl);
        assertTrue(statement.find(), "仓库必须包含供应商最终建表定义");
        /**
         * H2 不支持 MySQL 函数索引，以仅限测试库的生成列实现相同的空值归组约束。
         */
        String testDdl = statement.group().replace(
                "UNIQUE KEY `uk_supplier_code_org` (`supplier_code`, (COALESCE(`org_code`, '')))",
                "`_org_code_unique` varchar(20) GENERATED ALWAYS AS (COALESCE(`org_code`, '')), "
                        + "UNIQUE KEY `uk_supplier_code_org` (`supplier_code`, `_org_code_unique`)");
        try (var sql = session.getConnection().createStatement()) {
            sql.execute(testDdl);
        }
    }

    /**
     * 关闭数据库会话。
     */
    @AfterEach
    void close() {
        if (session != null) {
            session.close();
        }
    }

    /**
     * 默认主键、业务过滤及基础主键集合和审计时间范围均实际生效。
     */
    @Test
    void persistsDefaultIdAndFiltersCompleteQuery() {
        var first = row("S01");
        var second = row("S02");
        second.setSupplierType("TRADING");
        assertEquals(2, mapper.batchInsert(List.of(first, second)));
        assertNotNull(first.getId());
        var query = new SupplierDTO();
        query.setIds(List.of(first.getId(), second.getId()));
        query.setId(first.getId());
        query.setSupplierCode("S01");
        query.setSupplierName("供应");
        query.setSupplierType("RAW_MATERIAL");
        query.setSupplierGrade("A");
        query.setOrgId(11L);
        query.setOrgCode("ORG01");
        query.setOrgName("组织");
        query.setStatus("0");
        query.setCreateBy("tester");
        query.setCreateTimeStart(first.getCreateTime());
        query.setCreateTimeEnd(first.getCreateTime());
        query.setUpdateBy(first.getUpdateBy());
        query.setUpdateTimeStart(first.getUpdateTime());
        query.setUpdateTimeEnd(first.getUpdateTime());
        query.setRemark("备注");
        var rows = mapper.selectSupplierList(query);
        assertEquals(1, rows.size());
        assertEquals("生产组织", rows.get(0).getOrgName());
        assertEquals(first.getId(), mapper.selectBySupplierCodeAndOrgCode(query).getId());
        query.setIds(List.of(second.getId()));
        assertTrue(mapper.selectSupplierList(query).isEmpty());
        query.setIds(null);
        query.setSupplierType("TRADING");
        assertTrue(mapper.selectSupplierList(query).isEmpty());
    }

    /**
     * 批量修改能够清空可选组织，创建字段保持不变，数据库拒绝同一组织重复编码及非法类别。
     */
    @Test
    void clearsOrganizationAndEnforcesDatabaseConstraints() {
        var item = row("S01");
        mapper.batchInsert(List.of(item));
        Date created = item.getCreateTime();
        item.setOrgId(null);
        item.setOrgCode(null);
        item.setOrgName(null);
        item.setSupplierType(null);
        assertEquals(1, mapper.batchUpdate(List.of(item)));
        var stored = mapper.selectSupplierList(new SupplierDTO()).get(0);
        assertNull(stored.getOrgId());
        assertNull(stored.getOrgCode());
        assertNull(stored.getOrgName());
        assertNull(stored.getSupplierType());
        assertEquals(created, stored.getCreateTime());
        assertEquals(1, mapper.batchInsert(List.of(row("S01"))));
        var duplicate = row("S01");
        duplicate.setOrgCode(null);
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(duplicate)));
        var invalid = row("S03");
        invalid.setSupplierType("INVALID");
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(invalid)));
    }

    /**
     * 相同编码跨组织可保存，唯一查询严格匹配组织，空组织及修改目标组织同样受唯一约束保护。
     */
    @Test
    void enforcesCompositeUniquenessAndExactOrganizationLookup() {
        var first = row("SHARED");
        var second = row("SHARED");
        second.setOrgCode("ORG02");
        var unassigned = row("SHARED");
        unassigned.setOrgCode(null);
        assertEquals(3, mapper.batchInsert(List.of(first, second, unassigned)));
        var query = new SupplierDTO();
        query.setSupplierCode("SHARED");
        query.setOrgCode("ORG02");
        assertEquals(second.getId(), mapper.selectBySupplierCodeAndOrgCode(query).getId());
        query.setOrgCode("MISSING");
        assertNull(mapper.selectBySupplierCodeAndOrgCode(query));
        query.setOrgCode(null);
        assertEquals(unassigned.getId(), mapper.selectBySupplierCodeAndOrgCode(query).getId());
        query.setOrgCode("");
        assertEquals(unassigned.getId(), mapper.selectBySupplierCodeAndOrgCode(query).getId());
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(row("SHARED"))));
        var emptyOrg = row("SHARED");
        emptyOrg.setOrgCode("");
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(emptyOrg)));
        second.setOrgCode("ORG01");
        assertThrows(PersistenceException.class, () -> mapper.batchUpdate(List.of(second)));
    }

    /**
     * 构造带组织快照的有效供应商。
     *
     * @param code 供应商编码
     * @return 待持久化供应商
     */
    private Supplier row(String code) {
        var item = new Supplier();
        item.setSupplierCode(code);
        item.setSupplierName("测试供应商");
        item.setSupplierType("RAW_MATERIAL");
        item.setSupplierGrade("A");
        item.setOrgId(11L);
        item.setOrgCode("ORG01");
        item.setOrgName("生产组织");
        item.setStatus("0");
        item.setCreateBy("tester");
        item.setCreateTime(new Date(1000));
        item.setUpdateTime(new Date(2000));
        item.setRemark("测试备注");
        return item;
    }
}
