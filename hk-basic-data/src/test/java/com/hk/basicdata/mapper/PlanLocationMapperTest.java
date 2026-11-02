package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.dto.PlanLocationDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 计划地点真实映射和批量持久化测试。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
class PlanLocationMapperTest {

    /**
     * 验证多值插入生成主键、分批更新清空组织、查询条件和唯一约束。
     *
     * @throws Exception 数据库或映射加载失败时抛出
     */
    @Test
    void persistsBatchesAndClearsOptionalOrganization() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("plan-location", new JdbcTransactionFactory(), dataSource));
        String resource = "mapper/basicdata/PlanLocationMapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table plan_location (id bigint auto_increment primary key, "
                        + "plan_location_code varchar(20) not null unique, location_name varchar(50) not null, "
                        + "location_type varchar(20), org_id bigint, org_code varchar(20), org_name varchar(50), "
                        + "status char(1), create_by varchar(64), create_time timestamp, "
                        + "update_by varchar(64), update_time timestamp, remark varchar(500))");
            }
            PlanLocationMapper mapper = session.getMapper(PlanLocationMapper.class);
            PlanLocation first = location("PL-A");
            first.setOrgId(8L);
            first.setOrgCode("ORG");
            first.setOrgName("生产组织");
            PlanLocation second = location("PL-B");
            assertEquals(2, mapper.batchInsert(List.of(first, second)));
            assertNotNull(first.getId());
            assertNotNull(second.getId());
            assertNotEquals(first.getId(), second.getId());
            PlanLocationDTO query = new PlanLocationDTO();
            query.setOrgCode("ORG");
            assertEquals(1, mapper.selectPlanLocationList(query).size());
            first.setOrgId(null);
            first.setOrgCode(null);
            first.setOrgName(null);
            first.setLocationName("变更地点");
            assertEquals(2, mapper.batchUpdate(List.of(first, second), 1));
            query = new PlanLocationDTO();
            query.setId(first.getId());
            query.setLocationName("变更");
            query.setCreateTimeStart(new Date(0));
            var rows = mapper.selectPlanLocationList(query);
            assertEquals(1, rows.size());
            assertNull(rows.get(0).getOrgId());
            assertNull(rows.get(0).getOrgCode());
            assertEquals("admin", rows.get(0).getCreateBy());
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(location("PL-A"))));
        }
    }

    /**
     * 创建含审计信息的批量持久化数据。
     *
     * @param code 地点代码
     * @return 地点数据
     */
    private PlanLocation location(String code) {
        PlanLocation row = new PlanLocation();
        row.setPlanLocationCode(code);
        row.setLocationName("计划地点");
        row.setLocationType("工厂");
        row.setStatus("0");
        row.setStatus("0");
        row.setCreateBy("admin");
        row.setCreateTime(new Date());
        return row;
    }
}
