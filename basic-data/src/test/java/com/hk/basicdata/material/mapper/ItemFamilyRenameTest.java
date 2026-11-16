package com.hk.basicdata.material.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.domain.ItemGroupSpecification;
import com.hk.basicdata.material.domain.dto.ItemFamilyDTO;
import com.hk.basicdata.material.domain.dto.ItemGroupSpecificationDTO;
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
 * 验证物料组重命名后的真实映射、关联统计及数据库约束。
 *
 * @author hk
 * @date 2026-11-16 13:00:00
 */
class ItemFamilyRenameTest {

    /**
     * 当前测试独享的数据库会话。
     */
    private SqlSession session;

    /**
     * 物料组真实映射代理。
     */
    private ItemFamilyMapper families;

    /**
     * 物料组规格真实映射代理。
     */
    private ItemGroupSpecificationMapper specifications;

    /**
     * 加载实际映射和最终 DDL，测试库仅移除 MySQL 专属的字符集及索引存储参数。
     *
     * @throws Exception 映射或数据库初始化失败时抛出
     */
    @BeforeEach
    void prepare() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:item_family_" + UUID.randomUUID() + ";MODE=MySQL");
        var configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        for (String name : List.of("ItemFamily", "ItemGroupSpecification")) {
            String resource = "mapper/basicdata/material/" + name + "Mapper.xml";
            try (var input = Resources.getResourceAsStream(resource)) {
                new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
            }
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        families = session.getMapper(ItemFamilyMapper.class);
        specifications = session.getMapper(ItemGroupSpecificationMapper.class);
        Path root = Path.of("").toAbsolutePath();
        if (!Files.isDirectory(root.resolve("sql"))) {
            root = root.getParent();
        }
        String ddl = Files.readString(root.resolve("sql/mysql/hk-basic/01_基础主数据/DDL.sql"));
        for (String table : List.of("item_family", "item_group_specification")) {
            var match = Pattern.compile("CREATE TABLE IF NOT EXISTS `" + table + "`.*?;", Pattern.DOTALL).matcher(ddl);
            assertTrue(match.find());
            String statement = match.group().replaceAll("(?i)CHARACTER SET\\s+\\w+", "")
                    .replaceAll("(?i)COLLATE\\s*=?\\s*\\w+", "")
                    .replaceAll("(?i)USING\\s+BTREE", "")
                    .replaceAll("(?i)ROW_FORMAT\\s*=\\s*\\w+", "");
            try (var sql = session.getConnection().createStatement()) {
                sql.execute(statement);
            }
        }
        try (var sql = session.getConnection().createStatement()) {
            sql.execute("CREATE TABLE item(id bigint primary key, item_family_id varchar(20))");
        }
    }

    /**
     * 关闭隔离数据库会话。
     */
    @AfterEach
    void close() {
        if (session != null) {
            session.close();
        }
    }

    /**
     * 新表和字段支持批量新增、条件查询、修改和物料及规格引用统计。
     *
     * @throws Exception 测试关联物料写入失败时抛出
     */
    @Test
    void persistsRenamedFieldsAndCountsReferences() throws Exception {
        var family = new ItemFamily();
        family.setItemFamilyCode("F01");
        family.setItemFamilyName("物料组一");
        family.setAggLevel(1);
        family.setStatus("0");
        family.setCreateBy("test");
        family.setCreateTime(new Date());
        assertEquals(1, families.batchInsert(List.of(family)));
        assertNotNull(family.getId());
        assertEquals(family.getId(), families.selectByItemFamilyCode("F01").getId());
        var query = new ItemFamilyDTO();
        query.setItemFamilyCode("F01");
        query.setIds(List.of(family.getId()));
        assertEquals(1, families.selectItemFamilyList(query).size());
        var spec = new ItemGroupSpecification();
        spec.setItemGroupId(family.getId());
        spec.setItemGroupCode("F01");
        spec.setItemGroupName("物料组一");
        spec.setSpecification("尺寸");
        spec.setSpecificationData("10mm");
        spec.setStatus("0");
        spec.setCreateBy("test");
        spec.setCreateTime(new Date());
        assertEquals(1, specifications.batchInsert(List.of(spec)));
        var specQuery = new ItemGroupSpecificationDTO();
        specQuery.setItemGroupId(family.getId());
        specQuery.setItemGroupCode("F01");
        assertEquals(spec.getId(), specifications.selectItemGroupSpecificationList(specQuery).get(0).getId());
        assertEquals(spec.getId(), specifications.selectByItemFamilyAndSpecification(family.getId(), "尺寸").getId());
        spec.setSpecificationData("20mm");
        assertEquals(1, specifications.batchUpdate(List.of(spec)));
        assertEquals("20mm", specifications.selectById(spec.getId()).getSpecificationData());
        assertEquals(1, families.countSpecificationsByItemFamilyIds(List.of(family.getId())));
        try (var sql = session.getConnection().prepareStatement("INSERT INTO item(id,item_family_id) VALUES(?,?)")) {
            sql.setLong(1, 1L);
            sql.setString(2, family.getId().toString());
            sql.executeUpdate();
        }
        assertEquals(1, families.countItemsByItemFamilyIds(List.of(family.getId())));
        family.setItemFamilyName("物料组二");
        assertEquals(1, families.batchUpdate(List.of(family)));
        assertEquals("物料组二", families.selectItemFamilyOptions().get(0).getItemFamilyName());
        assertEquals(1, specifications.deleteById(spec.getId()));
        assertEquals(0, families.countSpecificationsByItemFamilyIds(List.of(family.getId())));
    }

    /**
     * 重命名后的编码唯一约束及层级范围约束仍由数据库执行。
     */
    @Test
    void preservesFamilyDatabaseConstraints() {
        var family = new ItemFamily();
        family.setItemFamilyCode("F01");
        family.setItemFamilyName("物料组");
        family.setAggLevel(1);
        family.setStatus("0");
        family.setCreateTime(new Date());
        assertEquals(1, families.batchInsert(List.of(family)));
        family.setId(null);
        assertThrows(PersistenceException.class, () -> families.batchInsert(List.of(family)));
        family.setId(null);
        family.setItemFamilyCode("F02");
        family.setAggLevel(100);
        assertThrows(PersistenceException.class, () -> families.batchInsert(List.of(family)));
    }
}
